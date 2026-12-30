package com.evcharging.service;

import com.evcharging.dto.BookingRequestDto;
import com.evcharging.entity.Booking;
import com.evcharging.entity.BookingStatus;

import java.time.LocalDate;
import java.util.List;

public interface BookingService {

    Booking createBooking(BookingRequestDto dto, Long userId);

    Booking findByIdWithDetails(Long bookingId);

    Booking findByIdForUser(Long bookingId, Long userId, boolean isAdmin);

    List<Booking> findBookingsForUser(Long userId);

    List<Booking> findAllBookings(BookingStatus status);

    Booking cancelBooking(Long bookingId, Long userId, boolean isAdmin);

    Booking updateBookingStatus(Long bookingId, BookingStatus status);

    List<String> getAvailableSlotsForCharger(Long chargerId, LocalDate date);

    List<String> getBookedSlotsForCharger(Long chargerId, LocalDate date);

    long countByUser(Long userId);

    long countByStatus(BookingStatus status);
}
