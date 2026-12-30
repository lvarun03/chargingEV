package com.evcharging.service.impl;

import com.evcharging.dto.ChargingStatusDto;
import com.evcharging.entity.*;
import com.evcharging.exception.ChargingException;
import com.evcharging.exception.ResourceNotFoundException;
import com.evcharging.repository.BookingRepository;
import com.evcharging.repository.ChargerRepository;
import com.evcharging.repository.ChargingSessionRepository;
import com.evcharging.service.ChargingService;
import com.evcharging.service.PaymentService;
import com.evcharging.util.CodeGenerator;
import com.evcharging.util.EnergyCalculator;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Software-based EV Charging Simulation Service using Java ScheduledExecutorService.
 * IMPORTANT: This is a software simulation for educational demonstration only.
 * It does NOT communicate with or control real EV hardware.
 *
 * Physics calculation:
 *   Energy (kWh) = Charger Power (kW) * (Simulated Elapsed Seconds / 3600)
 *   Cost (INR)   = Energy (kWh) * Price per kWh
 */
@Service
public class ChargingServiceImpl implements ChargingService {

    private static final Logger log = LoggerFactory.getLogger(ChargingServiceImpl.class);
    private static final BigDecimal FULL_SOC = new BigDecimal("100.00");

    private final ChargingSessionRepository sessionRepository;
    private final BookingRepository bookingRepository;
    private final ChargerRepository chargerRepository;
    private final PaymentService paymentService;
    private final TransactionTemplate transactionTemplate;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4, runnable -> {
        Thread t = new Thread(runnable, "ev-sim-worker");
        t.setDaemon(true);
        return t;
    });
    private final Map<Long, ScheduledFuture<?>> activeTasks = new ConcurrentHashMap<>();

    @Value("${app.charging.simulation-speed-multiplier:60}")
    private int speedMultiplier;

    @Value("${app.charging.default-initial-soc:20.0}")
    private BigDecimal defaultInitialSoc;

    @Value("${app.charging.ac-battery-capacity-kwh:40.0}")
    private BigDecimal acBatteryCapacityKwh;

    @Value("${app.charging.dc-battery-capacity-kwh:60.0}")
    private BigDecimal dcBatteryCapacityKwh;

    @Value("${app.charging.tick-interval-ms:1000}")
    private long tickIntervalMs;

    public ChargingServiceImpl(ChargingSessionRepository sessionRepository,
                               BookingRepository bookingRepository,
                               ChargerRepository chargerRepository,
                               PaymentService paymentService,
                               TransactionTemplate transactionTemplate) {
        this.sessionRepository = sessionRepository;
        this.bookingRepository = bookingRepository;
        this.chargerRepository = chargerRepository;
        this.paymentService = paymentService;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    @Transactional
    public ChargingSession startCharging(Long bookingId, Long userId, boolean isAdmin) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));

        if (!isAdmin && !booking.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to start charging for this booking.");
        }
        if (booking.getStatus() == BookingStatus.ACTIVE && booking.getChargingSession() != null) {
            return booking.getChargingSession();
        }
        if (!booking.canStartCharging()) {
            throw new ChargingException("Cannot start charging for a booking with status: " + booking.getStatus().getDisplayName());
        }

        Charger charger = booking.getCharger();
        if (charger.getStatus() != ChargerStatus.AVAILABLE) {
            throw new ChargingException("Charger " + charger.getChargerCode() + " is currently "
                    + charger.getStatus().getDisplayName() + ". Please wait until it is available.");
        }

        // Mark charger OCCUPIED and booking ACTIVE
        charger.setStatus(ChargerStatus.OCCUPIED);
        chargerRepository.save(charger);

        booking.setStatus(BookingStatus.ACTIVE);
        bookingRepository.save(booking);

        BigDecimal batteryCapacity = charger.getChargerType() == ChargerType.DC_FAST
                ? dcBatteryCapacityKwh : acBatteryCapacityKwh;

        ChargingSession session = new ChargingSession();
        session.setSessionCode(CodeGenerator.generateSessionCode());
        session.setBooking(booking);
        session.setUser(booking.getUser());
        session.setStation(booking.getStation());
        session.setCharger(charger);
        session.setStartTime(LocalDateTime.now());
        session.setPowerCapacityKw(charger.getPowerCapacityKw());
        session.setPricePerKwh(charger.getPricePerKwh());
        session.setBatteryCapacityKwh(batteryCapacity);
        session.setInitialSocPercent(defaultInitialSoc);
        session.setCurrentSocPercent(defaultInitialSoc);
        session.setSimulatedDurationSeconds(0L);
        session.setEnergyConsumedKwh(BigDecimal.ZERO);
        session.setTotalCost(BigDecimal.ZERO);
        session.setSpeedMultiplier(Math.max(1, speedMultiplier));
        session.setStatus(SessionStatus.IN_PROGRESS);

        ChargingSession saved = sessionRepository.save(session);
        scheduleSimulation(saved.getId());
        log.info("Started EV charging simulation session {} for booking {} (speed={}x)",
                saved.getSessionCode(), booking.getBookingCode(), saved.getSpeedMultiplier());
        return saved;
    }

    private void scheduleSimulation(Long sessionId) {
        cancelTask(sessionId);
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(() -> {
            try {
                advanceSimulationTick(sessionId);
            } catch (Exception ex) {
                log.error("Simulation tick error for session {}: {}", sessionId, ex.getMessage());
            }
        }, tickIntervalMs, tickIntervalMs, TimeUnit.MILLISECONDS);
        activeTasks.put(sessionId, future);
    }

    @Override
    public void advanceSimulationTick(Long sessionId) {
        Boolean shouldCancel = transactionTemplate.execute(status -> {
            ChargingSession session = sessionRepository.findByIdWithDetails(sessionId).orElse(null);
            if (session == null || session.getStatus() != SessionStatus.IN_PROGRESS) {
                return true;
            }

            long incrementSeconds = Math.max(1, session.getSpeedMultiplier());
            long newDurationSec = session.getSimulatedDurationSeconds() + incrementSeconds;
            BigDecimal energy = EnergyCalculator.calculateEnergyKwh(session.getPowerCapacityKw(), newDurationSec);
            BigDecimal maxEnergy = EnergyCalculator.maxEnergyForRemainingSoc(
                    session.getInitialSocPercent(), session.getBatteryCapacityKwh());

            boolean reachedFull = false;
            if (energy.compareTo(maxEnergy) >= 0) {
                energy = maxEnergy;
                reachedFull = true;
            }

            BigDecimal newSoc = EnergyCalculator.calculateSocPercent(
                    session.getInitialSocPercent(), energy, session.getBatteryCapacityKwh());
            BigDecimal cost = EnergyCalculator.calculateCost(energy, session.getPricePerKwh());

            session.setSimulatedDurationSeconds(newDurationSec);
            session.setEnergyConsumedKwh(energy);
            session.setCurrentSocPercent(reachedFull ? FULL_SOC : newSoc);
            session.setTotalCost(cost);

            if (reachedFull) {
                finalizeSession(session, SessionStatus.COMPLETED);
                return true;
            } else {
                sessionRepository.save(session);
                return false;
            }
        });

        if (Boolean.TRUE.equals(shouldCancel)) {
            cancelTask(sessionId);
        }
    }

    @Override
    @Transactional
    public ChargingSession stopCharging(Long sessionId, Long userId, boolean isAdmin) {
        cancelTask(sessionId);
        ChargingSession session = sessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Charging session not found with ID: " + sessionId));

        if (!isAdmin && !session.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to stop this charging session.");
        }
        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            return session;
        }

        // Ensure at least a tiny realistic energy reading if stopped within the very first second
        if (session.getSimulatedDurationSeconds() == 0) {
            long minSec = Math.max(1, session.getSpeedMultiplier());
            BigDecimal energy = EnergyCalculator.calculateEnergyKwh(session.getPowerCapacityKw(), minSec);
            session.setSimulatedDurationSeconds(minSec);
            session.setEnergyConsumedKwh(energy);
            session.setCurrentSocPercent(EnergyCalculator.calculateSocPercent(
                    session.getInitialSocPercent(), energy, session.getBatteryCapacityKwh()));
            session.setTotalCost(EnergyCalculator.calculateCost(energy, session.getPricePerKwh()));
        }

        return finalizeSession(session, SessionStatus.STOPPED);
    }

    private ChargingSession finalizeSession(ChargingSession session, SessionStatus endStatus) {
        session.setEndTime(LocalDateTime.now());
        session.setStatus(endStatus);
        session.setTotalCost(EnergyCalculator.calculateCost(session.getEnergyConsumedKwh(), session.getPricePerKwh()));
        ChargingSession saved = sessionRepository.save(session);

        // Release charger back to AVAILABLE (unless admin set it to MAINTENANCE)
        Charger charger = session.getCharger();
        if (charger.getStatus() == ChargerStatus.OCCUPIED) {
            charger.setStatus(ChargerStatus.AVAILABLE);
            chargerRepository.save(charger);
        }

        // Complete the associated booking
        Booking booking = session.getBooking();
        booking.setStatus(BookingStatus.COMPLETED);
        bookingRepository.save(booking);

        // Automatically generate invoice/bill
        paymentService.generateBillForSession(saved);
        log.info("Finalized session {} with status {}, energy={} kWh, cost=INR {}",
                saved.getSessionCode(), endStatus, saved.getEnergyConsumedKwh(), saved.getTotalCost());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public ChargingStatusDto getLiveStatus(Long sessionId, Long userId, boolean isAdmin) {
        ChargingSession session = sessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Charging session not found."));
        if (!isAdmin && !session.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to monitor this session.");
        }

        ChargingStatusDto dto = new ChargingStatusDto();
        dto.setSessionId(session.getId());
        dto.setSessionCode(session.getSessionCode());
        dto.setBookingCode(session.getBooking().getBookingCode());
        dto.setStationName(session.getStation().getName());
        dto.setChargerName(session.getCharger().getChargerName() + " (" + session.getCharger().getChargerCode() + ")");
        dto.setChargerType(session.getCharger().getChargerType().getDisplayName());
        dto.setStatus(session.getStatus().name());
        dto.setPowerCapacityKw(session.getPowerCapacityKw());
        dto.setPricePerKwh(session.getPricePerKwh());
        dto.setBatteryCapacityKwh(session.getBatteryCapacityKwh());
        dto.setInitialSocPercent(session.getInitialSocPercent());
        dto.setCurrentSocPercent(session.getCurrentSocPercent());
        dto.setSimulatedDurationSeconds(session.getSimulatedDurationSeconds());
        dto.setFormattedDuration(EnergyCalculator.formatDuration(session.getSimulatedDurationSeconds()));
        dto.setEnergyConsumedKwh(session.getEnergyConsumedKwh());
        dto.setEstimatedCost(session.getTotalCost());
        dto.setSpeedMultiplier(session.getSpeedMultiplier());
        dto.setFinished(session.getStatus() != SessionStatus.IN_PROGRESS);
        if (session.getPayment() != null) {
            dto.setPaymentId(session.getPayment().getId());
        }
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public ChargingSession findByIdWithDetails(Long sessionId) {
        return sessionRepository.findByIdWithDetails(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Charging session not found with ID: " + sessionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargingSession> findSessionsForUser(Long userId) {
        return sessionRepository.findByUserIdWithDetails(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargingSession> findAllSessions() {
        return sessionRepository.findAllWithDetails();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveSessions() {
        return sessionRepository.countByStatus(SessionStatus.IN_PROGRESS);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveSessionsForUser(Long userId) {
        return sessionRepository.countByUserIdAndStatus(userId, SessionStatus.IN_PROGRESS);
    }

    private void cancelTask(Long sessionId) {
        ScheduledFuture<?> existing = activeTasks.remove(sessionId);
        if (existing != null) {
            existing.cancel(false);
        }
    }

    @PreDestroy
    public void shutdown() {
        activeTasks.values().forEach(f -> f.cancel(false));
        activeTasks.clear();
        scheduler.shutdownNow();
    }
}
