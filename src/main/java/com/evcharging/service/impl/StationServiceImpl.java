package com.evcharging.service.impl;

import com.evcharging.dto.ChargerFormDto;
import com.evcharging.dto.StationFormDto;
import com.evcharging.entity.*;
import com.evcharging.exception.DuplicateResourceException;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.exception.ResourceNotFoundException;
import com.evcharging.repository.BookingRepository;
import com.evcharging.repository.ChargerRepository;
import com.evcharging.repository.ChargingSessionRepository;
import com.evcharging.repository.StationRepository;
import com.evcharging.service.StationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StationServiceImpl implements StationService {

    private final StationRepository stationRepository;
    private final ChargerRepository chargerRepository;
    private final BookingRepository bookingRepository;
    private final ChargingSessionRepository sessionRepository;

    public StationServiceImpl(StationRepository stationRepository,
                              ChargerRepository chargerRepository,
                              BookingRepository bookingRepository,
                              ChargingSessionRepository sessionRepository) {
        this.stationRepository = stationRepository;
        this.chargerRepository = chargerRepository;
        this.bookingRepository = bookingRepository;
        this.sessionRepository = sessionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargingStation> findAllStations() {
        return stationRepository.findAllWithChargers();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargingStation> searchStations(String keyword, String city, ChargerType chargerType) {
        String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String cleanCity = (city != null && !city.isBlank()) ? city.trim() : null;
        return stationRepository.searchStations(cleanKeyword, cleanCity, chargerType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findAllCities() {
        return stationRepository.findAllDistinctCities();
    }

    @Override
    @Transactional(readOnly = true)
    public ChargingStation findByIdWithChargers(Long id) {
        return stationRepository.findByIdWithChargers(id)
                .orElseThrow(() -> new ResourceNotFoundException("Charging station not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public ChargingStation findById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Charging station not found with ID: " + id));
    }

    @Override
    @Transactional
    public ChargingStation createStation(StationFormDto dto) {
        String code = dto.getStationCode().trim().toUpperCase();
        if (stationRepository.existsByStationCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Station code '" + code + "' already exists.");
        }

        ChargingStation station = new ChargingStation(
                code,
                dto.getName().trim(),
                dto.getAddress().trim(),
                dto.getCity().trim(),
                dto.getState().trim(),
                dto.getChargerType(),
                dto.getChargingCapacityKw(),
                dto.getPricePerKwh(),
                dto.getStatus(),
                dto.getOpeningHours() == null || dto.getOpeningHours().isBlank() ? "24/7" : dto.getOpeningHours().trim(),
                dto.getAmenities() == null ? null : dto.getAmenities().trim(),
                dto.getDescription() == null ? null : dto.getDescription().trim()
        );

        int initialCount = dto.getInitialChargers() == null ? 0 : dto.getInitialChargers();
        for (int i = 1; i <= initialCount; i++) {
            String connector = dto.getChargerType() == ChargerType.DC_FAST ? "CCS2" : "Type 2";
            String chargerCode = code + "-" + (dto.getChargerType() == ChargerType.DC_FAST ? "DC" : "AC") + i;
            Charger charger = new Charger(
                    station,
                    chargerCode,
                    "Bay " + i + " (" + dto.getChargerType().getDisplayName() + ")",
                    dto.getChargerType(),
                    connector,
                    dto.getChargingCapacityKw(),
                    dto.getPricePerKwh(),
                    ChargerStatus.AVAILABLE
            );
            station.addCharger(charger);
        }

        return stationRepository.save(station);
    }

    @Override
    @Transactional
    public ChargingStation updateStation(Long id, StationFormDto dto) {
        ChargingStation station = findByIdWithChargers(id);
        String newCode = dto.getStationCode().trim().toUpperCase();
        if (!station.getStationCode().equalsIgnoreCase(newCode) && stationRepository.existsByStationCodeIgnoreCase(newCode)) {
            throw new DuplicateResourceException("Station code '" + newCode + "' already exists.");
        }

        station.setStationCode(newCode);
        station.setName(dto.getName().trim());
        station.setAddress(dto.getAddress().trim());
        station.setCity(dto.getCity().trim());
        station.setState(dto.getState().trim());
        station.setChargerType(dto.getChargerType());
        station.setChargingCapacityKw(dto.getChargingCapacityKw());
        station.setPricePerKwh(dto.getPricePerKwh());
        station.setStatus(dto.getStatus());
        station.setOpeningHours(dto.getOpeningHours() == null || dto.getOpeningHours().isBlank() ? "24/7" : dto.getOpeningHours().trim());
        station.setAmenities(dto.getAmenities() == null ? null : dto.getAmenities().trim());
        station.setDescription(dto.getDescription() == null ? null : dto.getDescription().trim());
        station.setTotalChargers(station.getChargers().size());

        return stationRepository.save(station);
    }

    @Override
    @Transactional
    public void deleteStationSafely(Long id) {
        ChargingStation station = findByIdWithChargers(id);
        long activeBookings = bookingRepository.countByStationIdAndStatusIn(
                id, List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED, BookingStatus.ACTIVE));
        if (activeBookings > 0) {
            throw new InvalidOperationException(
                    "Cannot delete station '" + station.getName() + "' because it has " + activeBookings + " active/upcoming booking(s).");
        }
        long historicalBookings = bookingRepository.countByStationId(id);
        long historicalSessions = sessionRepository.countByStationId(id);
        if (historicalBookings > 0 || historicalSessions > 0) {
            station.setStatus(StationStatus.INACTIVE);
            station.getChargers().forEach(c -> c.setStatus(ChargerStatus.MAINTENANCE));
            stationRepository.save(station);
            throw new InvalidOperationException(
                    "Station '" + station.getName() + "' has historical bookings/sessions so it was marked INACTIVE instead of permanently deleted.");
        }
        stationRepository.delete(station);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Charger> findAllChargers() {
        return chargerRepository.findAllWithStation();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Charger> findChargersByStation(Long stationId) {
        return chargerRepository.findByStationIdOrderByChargerCodeAsc(stationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Charger> findAvailableChargersByStation(Long stationId) {
        return chargerRepository.findByStationIdAndStatusOrderByChargerCodeAsc(stationId, ChargerStatus.AVAILABLE);
    }

    @Override
    @Transactional(readOnly = true)
    public Charger findChargerById(Long chargerId) {
        return chargerRepository.findByIdWithStation(chargerId)
                .orElseThrow(() -> new ResourceNotFoundException("Charger not found with ID: " + chargerId));
    }

    @Override
    @Transactional
    public Charger addCharger(ChargerFormDto dto) {
        ChargingStation station = findByIdWithChargers(dto.getStationId());
        String code = dto.getChargerCode().trim().toUpperCase();
        if (chargerRepository.existsByChargerCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Charger code '" + code + "' already exists.");
        }

        Charger charger = new Charger(
                station,
                code,
                dto.getChargerName().trim(),
                dto.getChargerType(),
                dto.getConnectorType().trim(),
                dto.getPowerCapacityKw(),
                dto.getPricePerKwh(),
                dto.getStatus()
        );
        station.addCharger(charger);
        stationRepository.save(station);
        return chargerRepository.findByChargerCodeIgnoreCase(code).orElse(charger);
    }

    @Override
    @Transactional
    public Charger updateChargerStatus(Long chargerId, ChargerStatus status) {
        Charger charger = findChargerById(chargerId);
        if (charger.getStatus() == ChargerStatus.OCCUPIED && status != ChargerStatus.OCCUPIED) {
            long activeBookings = bookingRepository.countByChargerIdAndStatusIn(
                    chargerId, List.of(BookingStatus.ACTIVE));
            if (activeBookings > 0) {
                throw new InvalidOperationException("Cannot change charger status while a charging session is active.");
            }
        }
        charger.setStatus(status);
        return chargerRepository.save(charger);
    }

    @Override
    @Transactional
    public void deleteChargerSafely(Long chargerId) {
        Charger charger = findChargerById(chargerId);
        if (charger.getStatus() == ChargerStatus.OCCUPIED) {
            throw new InvalidOperationException("Cannot delete an occupied charger.");
        }
        if (bookingRepository.countByChargerId(chargerId) > 0 || sessionRepository.countByChargerId(chargerId) > 0) {
            throw new InvalidOperationException("Cannot delete charger '" + charger.getChargerCode()
                    + "' because it has existing booking/session history. Set it to MAINTENANCE instead.");
        }
        ChargingStation station = charger.getStation();
        station.removeCharger(charger);
        stationRepository.save(station);
    }

    @Override
    @Transactional(readOnly = true)
    public long countStations() {
        return stationRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countChargers() {
        return chargerRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countChargersByStatus(ChargerStatus status) {
        return chargerRepository.countByStatus(status);
    }
}
