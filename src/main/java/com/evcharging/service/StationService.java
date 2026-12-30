package com.evcharging.service;

import com.evcharging.dto.ChargerFormDto;
import com.evcharging.dto.StationFormDto;
import com.evcharging.entity.Charger;
import com.evcharging.entity.ChargerStatus;
import com.evcharging.entity.ChargerType;
import com.evcharging.entity.ChargingStation;

import java.util.List;

public interface StationService {

    List<ChargingStation> findAllStations();

    List<ChargingStation> searchStations(String keyword, String city, ChargerType chargerType);

    List<String> findAllCities();

    ChargingStation findByIdWithChargers(Long id);

    ChargingStation findById(Long id);

    ChargingStation createStation(StationFormDto dto);

    ChargingStation updateStation(Long id, StationFormDto dto);

    void deleteStationSafely(Long id);

    List<Charger> findAllChargers();

    List<Charger> findChargersByStation(Long stationId);

    List<Charger> findAvailableChargersByStation(Long stationId);

    Charger findChargerById(Long chargerId);

    Charger addCharger(ChargerFormDto dto);

    Charger updateChargerStatus(Long chargerId, ChargerStatus status);

    void deleteChargerSafely(Long chargerId);

    long countStations();

    long countChargers();

    long countChargersByStatus(ChargerStatus status);
}
