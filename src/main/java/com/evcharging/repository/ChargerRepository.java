package com.evcharging.repository;

import com.evcharging.entity.Charger;
import com.evcharging.entity.ChargerStatus;
import com.evcharging.entity.ChargerType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChargerRepository extends JpaRepository<Charger, Long> {

    Optional<Charger> findByChargerCodeIgnoreCase(String chargerCode);

    boolean existsByChargerCodeIgnoreCase(String chargerCode);

    List<Charger> findByStationIdOrderByChargerCodeAsc(Long stationId);

    List<Charger> findByStationIdAndStatusOrderByChargerCodeAsc(Long stationId, ChargerStatus status);

    long countByStatus(ChargerStatus status);

    long countByChargerType(ChargerType chargerType);

    @Query("SELECT c FROM Charger c JOIN FETCH c.station ORDER BY c.station.name ASC, c.chargerCode ASC")
    List<Charger> findAllWithStation();

    @Query("SELECT c FROM Charger c JOIN FETCH c.station WHERE c.id = :id")
    Optional<Charger> findByIdWithStation(Long id);
}
