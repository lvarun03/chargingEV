package com.evcharging.service.impl;

import com.evcharging.dto.BookingRequestDto;
import com.evcharging.entity.*;
import com.evcharging.exception.BookingConflictException;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.exception.ResourceNotFoundException;
import com.evcharging.repository.BookingRepository;
import com.evcharging.repository.ChargerRepository;
import com.evcharging.repository.StationRepository;
import com.evcharging.repository.UserRepository;
import com.evcharging.service.BookingService;
import com.evcharging.util.CodeGenerator;
import com.evcharging.util.TimeSlotUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookingServiceImpl implements BookingService {

    private static final List<BookingStatus> BLOCKING_STATUSES = List.of(
            BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.ACTIVE
    );

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final StationRepository stationRepository;
    private final ChargerRepository chargerRepository;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              UserRepository userRepository,
                              StationRepository stationRepository,
                              ChargerRepository chargerRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.stationRepository = stationRepository;
        this.chargerRepository = chargerRepository;
    }

    @Override
    @Transactional
    public Booking createBooking(BookingRequestDto dto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        ChargingStation station = stationRepository.findById(dto.getStationId())
                .orElseThrow(() -> new ResourceNotFoundException("Charging station not found."));
        Charger charger = chargerRepository.findByIdWithStation(dto.getChargerId())
                .orElseThrow(() -> new ResourceNotFoundException("Charger not found."));

        if (station.getStatus() != StationStatus.ACTIVE) {
            throw new InvalidOperationException("This charging station is currently not active for bookings.");
        }
        if (!charger.getStation().getId().equals(station.getId())) {
            throw new InvalidOperationException("Selected charger does not belong to the chosen station.");
        }
        if (charger.getStatus() == ChargerStatus.MAINTENANCE) {
            throw new InvalidOperationException("Selected charger is currently under maintenance.");
        }
        if (dto.getBookingDate() == null || dto.getBookingDate().isBefore(LocalDate.now())) {
            throw new InvalidOperationException("Booking date cannot be in the past.");
        }
        if (!TimeSlotUtil.isValidSlot(dto.getTimeSlot())) {
            throw new InvalidOperationException("Invalid time slot selected.");
        }

        // Prevent double booking of the same charger on the same date & time slot
        boolean alreadyBooked = bookingRepository.existsByChargerIdAndBookingDateAndTimeSlotAndStatusIn(
                charger.getId(), dto.getBookingDate(), dto.getTimeSlot(), BLOCKING_STATUSES);
        if (alreadyBooked) {
            throw new BookingConflictException(
                    "Charger " + charger.getChargerCode() + " is already booked on "
                            + dto.getBookingDate() + " for slot " + dto.getTimeSlot()
                            + ". Please choose another slot or charger.");
        }

        Booking booking = new Booking();
        booking.setBookingCode(CodeGenerator.generateBookingCode());
        booking.setUser(user);
        booking.setStation(station);
        booking.setCharger(charger);
        booking.setBookingDate(dto.getBookingDate());
        booking.setTimeSlot(dto.getTimeSlot());
        booking.setEstimatedDurationMinutes(60);
        booking.setVehicleNumber(dto.getVehicleNumber() == null ? null : dto.getVehicleNumber().trim().toUpperCase());
        booking.setVehicleModel(dto.getVehicleModel() == null ? null : dto.getVehicleModel().trim());
        booking.setNotes(dto.getNotes() == null ? null : dto.getNotes().trim());
        booking.setStatus(BookingStatus.CONFIRMED);

        return bookingRepository.save(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public Booking findByIdWithDetails(Long bookingId) {
        return bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with ID: " + bookingId));
    }

    @Override
    @Transactional(readOnly = true)
    public Booking findByIdForUser(Long bookingId, Long userId, boolean isAdmin) {
        Booking booking = findByIdWithDetails(bookingId);
        if (!isAdmin && !booking.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to view this booking.");
        }
        return booking;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> findBookingsForUser(Long userId) {
        return bookingRepository.findByUserIdWithDetails(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Booking> findAllBookings(BookingStatus status) {
        if (status != null) {
            return bookingRepository.findByStatusWithDetails(status);
        }
        return bookingRepository.findAllWithDetails();
    }

    @Override
    @Transactional
    public Booking cancelBooking(Long bookingId, Long userId, boolean isAdmin) {
        Booking booking = findByIdForUser(bookingId, userId, isAdmin);
        if (!booking.canCancel()) {
            throw new InvalidOperationException(
                    "Booking " + booking.getBookingCode() + " cannot be cancelled because its status is "
                            + booking.getStatus().getDisplayName() + ".");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional
    public Booking updateBookingStatus(Long bookingId, BookingStatus status) {
        Booking booking = findByIdWithDetails(bookingId);
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAvailableSlotsForCharger(Long chargerId, LocalDate date) {
        List<String> booked = getBookedSlotsForCharger(chargerId, date);
        return TimeSlotUtil.getAvailableTimeSlots().stream()
                .filter(slot -> !booked.contains(slot))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getBookedSlotsForCharger(Long chargerId, LocalDate date) {
        if (chargerId == null || date == null) {
            return List.of();
        }
        return bookingRepository.findBookedSlots(chargerId, date, BLOCKING_STATUSES);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByUser(Long userId) {
        return bookingRepository.countByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(BookingStatus status) {
        return bookingRepository.countByStatus(status);
    }
}
