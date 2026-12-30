package com.evcharging.service.impl;

import com.evcharging.dto.AdminDashboardDto;
import com.evcharging.dto.CustomerDashboardDto;
import com.evcharging.entity.*;
import com.evcharging.repository.*;
import com.evcharging.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final StationRepository stationRepository;
    private final ChargerRepository chargerRepository;
    private final BookingRepository bookingRepository;
    private final ChargingSessionRepository sessionRepository;
    private final PaymentRepository paymentRepository;

    public DashboardServiceImpl(UserRepository userRepository,
                                StationRepository stationRepository,
                                ChargerRepository chargerRepository,
                                BookingRepository bookingRepository,
                                ChargingSessionRepository sessionRepository,
                                PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.stationRepository = stationRepository;
        this.chargerRepository = chargerRepository;
        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDashboardDto getCustomerDashboard(Long userId) {
        CustomerDashboardDto dto = new CustomerDashboardDto();
        dto.setTotalStations(stationRepository.count());
        dto.setTotalChargers(chargerRepository.count());
        dto.setAvailableChargers(chargerRepository.countByStatus(ChargerStatus.AVAILABLE));
        dto.setOccupiedChargers(chargerRepository.countByStatus(ChargerStatus.OCCUPIED));
        dto.setTotalBookings(bookingRepository.countByUserId(userId));
        dto.setActiveSessions(sessionRepository.countByUserIdAndStatus(userId, SessionStatus.IN_PROGRESS));

        BigDecimal spent = paymentRepository.sumTotalAmountByUserAndStatus(userId, PaymentStatus.PAID);
        dto.setTotalExpenditure(spent == null ? BigDecimal.ZERO : spent);

        List<ChargingSession> userSessions = sessionRepository.findByUserIdWithDetails(userId);
        BigDecimal totalEnergy = userSessions.stream()
                .map(ChargingSession::getEnergyConsumedKwh)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dto.setTotalEnergyKwh(totalEnergy);
        dto.setRecentSessions(userSessions.stream().limit(6).toList());

        List<Booking> upcoming = bookingRepository.findByUserIdWithDetails(userId).stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED
                        || b.getStatus() == BookingStatus.PENDING
                        || b.getStatus() == BookingStatus.ACTIVE)
                .limit(5)
                .toList();
        dto.setUpcomingBookings(upcoming);

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardDto getAdminDashboard() {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(userRepository.countByRole(Role.CUSTOMER));
        dto.setTotalStations(stationRepository.count());
        dto.setTotalChargers(chargerRepository.count());
        dto.setAvailableChargers(chargerRepository.countByStatus(ChargerStatus.AVAILABLE));
        dto.setOccupiedChargers(chargerRepository.countByStatus(ChargerStatus.OCCUPIED));
        dto.setMaintenanceChargers(chargerRepository.countByStatus(ChargerStatus.MAINTENANCE));
        dto.setActiveSessions(sessionRepository.countByStatus(SessionStatus.IN_PROGRESS));
        dto.setTotalBookings(bookingRepository.count());
        dto.setCompletedBookings(bookingRepository.countByStatus(BookingStatus.COMPLETED));
        dto.setPendingPayments(paymentRepository.countByPaymentStatus(PaymentStatus.PENDING));

        BigDecimal revenue = paymentRepository.sumTotalAmountByStatus(PaymentStatus.PAID);
        dto.setTotalRevenue(revenue == null ? BigDecimal.ZERO : revenue);

        dto.setRecentSessions(sessionRepository.findAllWithDetails().stream().limit(8).toList());

        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (BookingStatus status : BookingStatus.values()) {
            statusCounts.put(status.getDisplayName(), bookingRepository.countByStatus(status));
        }
        dto.setBookingsByStatus(statusCounts);

        Map<String, BigDecimal> revenueByStation = new LinkedHashMap<>();
        paymentRepository.findAllWithDetails().stream()
                .filter(p -> p.getPaymentStatus() == PaymentStatus.PAID)
                .forEach(p -> {
                    String stationCity = p.getChargingSession().getStation().getCity();
                    revenueByStation.merge(stationCity, p.getTotalAmount(), BigDecimal::add);
                });
        dto.setRevenueByStation(revenueByStation);

        return dto;
    }
}
