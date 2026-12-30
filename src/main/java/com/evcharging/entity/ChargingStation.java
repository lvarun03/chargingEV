package com.evcharging.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an EV charging station located in an Indian city.
 */
@Entity
@Table(name = "charging_stations", uniqueConstraints = {
    @UniqueConstraint(name = "uk_station_code", columnNames = "station_code")
})
public class ChargingStation extends BaseEntity {

    @Column(name = "station_code", nullable = false, unique = true, length = 30)
    private String stationCode;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "city", nullable = false, length = 80)
    private String city;

    @Column(name = "state", nullable = false, length = 80)
    private String state;

    @Column(name = "charger_type", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private ChargerType chargerType;

    @Column(name = "charging_capacity_kw", nullable = false, precision = 7, scale = 2)
    private BigDecimal chargingCapacityKw;

    @Column(name = "price_per_kwh", nullable = false, precision = 7, scale = 2)
    private BigDecimal pricePerKwh;

    @Column(name = "total_chargers", nullable = false)
    private Integer totalChargers = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StationStatus status = StationStatus.ACTIVE;

    @Column(name = "opening_hours", length = 60)
    private String openingHours = "24/7";

    @Column(name = "amenities", length = 255)
    private String amenities;

    @Column(name = "description", length = 500)
    private String description;

    @OneToMany(mappedBy = "station", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Charger> chargers = new ArrayList<>();

    public ChargingStation() {
    }

    public ChargingStation(String stationCode, String name, String address, String city, String state,
                           ChargerType chargerType, BigDecimal chargingCapacityKw, BigDecimal pricePerKwh,
                           StationStatus status, String openingHours, String amenities, String description) {
        this.stationCode = stationCode;
        this.name = name;
        this.address = address;
        this.city = city;
        this.state = state;
        this.chargerType = chargerType;
        this.chargingCapacityKw = chargingCapacityKw;
        this.pricePerKwh = pricePerKwh;
        this.status = status;
        this.openingHours = openingHours;
        this.amenities = amenities;
        this.description = description;
    }

    public void addCharger(Charger charger) {
        chargers.add(charger);
        charger.setStation(this);
        this.totalChargers = chargers.size();
    }

    public void removeCharger(Charger charger) {
        chargers.remove(charger);
        charger.setStation(null);
        this.totalChargers = chargers.size();
    }

    public long getAvailableChargersCount() {
        if (chargers == null) {
            return 0;
        }
        return chargers.stream()
                .filter(c -> c.getStatus() == ChargerStatus.AVAILABLE)
                .count();
    }

    public long getOccupiedChargersCount() {
        if (chargers == null) {
            return 0;
        }
        return chargers.stream()
                .filter(c -> c.getStatus() == ChargerStatus.OCCUPIED)
                .count();
    }

    public long getMaintenanceChargersCount() {
        if (chargers == null) {
            return 0;
        }
        return chargers.stream()
                .filter(c -> c.getStatus() == ChargerStatus.MAINTENANCE)
                .count();
    }

    public String getAvailabilityLabel() {
        if (this.status != StationStatus.ACTIVE) {
            return this.status.getDisplayName();
        }
        long available = getAvailableChargersCount();
        if (available > 0) {
            return "Available";
        }
        return chargers != null && !chargers.isEmpty() ? "Busy" : "No Chargers";
    }

    // Getters and Setters
    public String getStationCode() {
        return stationCode;
    }

    public void setStationCode(String stationCode) {
        this.stationCode = stationCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public ChargerType getChargerType() {
        return chargerType;
    }

    public void setChargerType(ChargerType chargerType) {
        this.chargerType = chargerType;
    }

    public BigDecimal getChargingCapacityKw() {
        return chargingCapacityKw;
    }

    public void setChargingCapacityKw(BigDecimal chargingCapacityKw) {
        this.chargingCapacityKw = chargingCapacityKw;
    }

    public BigDecimal getPricePerKwh() {
        return pricePerKwh;
    }

    public void setPricePerKwh(BigDecimal pricePerKwh) {
        this.pricePerKwh = pricePerKwh;
    }

    public Integer getTotalChargers() {
        return totalChargers;
    }

    public void setTotalChargers(Integer totalChargers) {
        this.totalChargers = totalChargers;
    }

    public StationStatus getStatus() {
        return status;
    }

    public void setStatus(StationStatus status) {
        this.status = status;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public String getAmenities() {
        return amenities;
    }

    public void setAmenities(String amenities) {
        this.amenities = amenities;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Charger> getChargers() {
        return chargers;
    }

    public void setChargers(List<Charger> chargers) {
        this.chargers = chargers;
    }
}
