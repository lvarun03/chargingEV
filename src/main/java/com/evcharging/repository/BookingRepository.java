package com.evcharging.repository;

import com.evcharging.entity.Booking;
import com.evcharging.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByBookingCodeIgnoreCase(String bookingCode);

    @Query("SELECT b FROM Booking b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH b.station " +
           "JOIN FETCH b.charger " +
           "LEFT JOIN FETCH b.chargingSession " +
           "WHERE b.id = :id")
    Optional<Booking> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT b FROM Booking b " +
           "JOIN FETCH b.station " +
           "JOIN FETCH b.charger " +
           "LEFT JOIN FETCH b.chargingSession " +
           "WHERE b.user.id = :userId " +
           "ORDER BY b.createdAt DESC")
    List<Booking> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("SELECT b FROM Booking b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH b.station " +
           "JOIN FETCH b.charger " +
           "LEFT JOIN FETCH b.chargingSession " +
           "ORDER BY b.createdAt DESC")
    List<Booking> findAllWithDetails();

    @Query("SELECT b FROM Booking b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH b.station " +
           "JOIN FETCH b.charger " +
           "LEFT JOIN FETCH b.chargingSession " +
           "WHERE b.status = :status " +
           "ORDER BY b.createdAt DESC")
    List<Booking> findByStatusWithDetails(@Param("status") BookingStatus status);

    boolean existsByChargerIdAndBookingDateAndTimeSlotAndStatusIn(
            Long chargerId,
            LocalDate bookingDate,
            String timeSlot,
            Collection<BookingStatus> statuses);

    @Query("SELECT b.timeSlot FROM Booking b " +
           "WHERE b.charger.id = :chargerId " +
           "AND b.bookingDate = :bookingDate " +
           "AND b.status IN :statuses")
    List<String> findBookedSlots(@Param("chargerId") Long chargerId,
                                 @Param("bookingDate") LocalDate bookingDate,
                                 @Param("statuses") Collection<BookingStatus> statuses);

    long countByUserId(Long userId);

    long countByStatus(BookingStatus status);

    long countByStationId(Long stationId);

    long countByChargerId(Long chargerId);

    long countByStationIdAndStatusIn(Long stationId, Collection<BookingStatus> statuses);

    long countByChargerIdAndStatusIn(Long chargerId, Collection<BookingStatus> statuses);
}
