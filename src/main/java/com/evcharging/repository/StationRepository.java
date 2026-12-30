package com.evcharging.repository;

import com.evcharging.entity.ChargerType;
import com.evcharging.entity.ChargingStation;
import com.evcharging.entity.StationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StationRepository extends JpaRepository<ChargingStation, Long> {

    Optional<ChargingStation> findByStationCodeIgnoreCase(String stationCode);

    boolean existsByStationCodeIgnoreCase(String stationCode);

    List<ChargingStation> findByStatusOrderByNameAsc(StationStatus status);

    @Query("SELECT DISTINCT s.city FROM ChargingStation s ORDER BY s.city ASC")
    List<String> findAllDistinctCities();

    @Query("SELECT DISTINCT s FROM ChargingStation s LEFT JOIN FETCH s.chargers WHERE s.id = :id")
    Optional<ChargingStation> findByIdWithChargers(@Param("id") Long id);

    @Query("SELECT DISTINCT s FROM ChargingStation s LEFT JOIN FETCH s.chargers " +
           "WHERE (:keyword IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "       OR LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "       OR LOWER(s.city) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:city IS NULL OR LOWER(s.city) = LOWER(:city)) " +
           "AND (:chargerType IS NULL OR s.chargerType = :chargerType " +
           "     OR EXISTS (SELECT c FROM Charger c WHERE c.station = s AND c.chargerType = :chargerType)) " +
           "ORDER BY s.name ASC")
    List<ChargingStation> searchStations(@Param("keyword") String keyword,
                                         @Param("city") String city,
                                         @Param("chargerType") ChargerType chargerType);

    @Query("SELECT DISTINCT s FROM ChargingStation s LEFT JOIN FETCH s.chargers ORDER BY s.city ASC, s.name ASC")
    List<ChargingStation> findAllWithChargers();
}
