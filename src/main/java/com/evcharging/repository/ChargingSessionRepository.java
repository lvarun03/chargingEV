package com.evcharging.repository;

import com.evcharging.entity.ChargingSession;
import com.evcharging.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChargingSessionRepository extends JpaRepository<ChargingSession, Long> {

    Optional<ChargingSession> findBySessionCodeIgnoreCase(String sessionCode);

    Optional<ChargingSession> findByBookingId(Long bookingId);

    @Query("SELECT cs FROM ChargingSession cs " +
           "JOIN FETCH cs.user " +
           "JOIN FETCH cs.station " +
           "JOIN FETCH cs.charger " +
           "JOIN FETCH cs.booking " +
           "LEFT JOIN FETCH cs.payment " +
           "WHERE cs.id = :id")
    Optional<ChargingSession> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT cs FROM ChargingSession cs " +
           "JOIN FETCH cs.station " +
           "JOIN FETCH cs.charger " +
           "JOIN FETCH cs.booking " +
           "LEFT JOIN FETCH cs.payment " +
           "WHERE cs.user.id = :userId " +
           "ORDER BY cs.startTime DESC")
    List<ChargingSession> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("SELECT cs FROM ChargingSession cs " +
           "JOIN FETCH cs.user " +
           "JOIN FETCH cs.station " +
           "JOIN FETCH cs.charger " +
           "JOIN FETCH cs.booking " +
           "LEFT JOIN FETCH cs.payment " +
           "ORDER BY cs.startTime DESC")
    List<ChargingSession> findAllWithDetails();

    List<ChargingSession> findByStatus(SessionStatus status);

    long countByStatus(SessionStatus status);

    long countByUserIdAndStatus(Long userId, SessionStatus status);

    long countByStationId(Long stationId);

    long countByChargerId(Long chargerId);
}
