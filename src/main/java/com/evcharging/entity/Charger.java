package com.evcharging.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an individual EV charger unit inside a charging station.
 */
@Entity
@Table(name = "chargers", uniqueConstraints = {
    @UniqueConstraint(name = "uk_charger_code", columnNames = "charger_code")
})
public class Charger extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id", nullable = false, foreignKey = @ForeignKey(name = "fk_chargers_station"))
    private ChargingStation station;

    @Column(name = "charger_code", nullable = false, unique = true, length = 30)
    private String chargerCode;

    @Column(name = "charger_name", nullable = false, length = 80)
    private String chargerName;

    @Enumerated(EnumType.STRING)
    @Column(name = "charger_type", nullable = false, length = 20)
    private ChargerType chargerType;

    @Column(name = "connector_type", nullable = false, length = 40)
    private String connectorType;

    @Column(name = "power_capacity_kw", nullable = false, precision = 7, scale = 2)
    private BigDecimal powerCapacityKw;

    @Column(name = "price_per_kwh", nullable = false, precision = 7, scale = 2)
    private BigDecimal pricePerKwh;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ChargerStatus status = ChargerStatus.AVAILABLE;

    @OneToMany(mappedBy = "charger", fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    public Charger() {
    }

    public Charger(ChargingStation station, String chargerCode, String chargerName, ChargerType chargerType,
                   String connectorType, BigDecimal powerCapacityKw, BigDecimal pricePerKwh, ChargerStatus status) {
        this.station = station;
        this.chargerCode = chargerCode;
        this.chargerName = chargerName;
        this.chargerType = chargerType;
        this.connectorType = connectorType;
        this.powerCapacityKw = powerCapacityKw;
        this.pricePerKwh = pricePerKwh;
        this.status = status;
    }

    public ChargingStation getStation() {
        return station;
    }

    public void setStation(ChargingStation station) {
        this.station = station;
    }

    public String getChargerCode() {
        return chargerCode;
    }

    public void setChargerCode(String chargerCode) {
        this.chargerCode = chargerCode;
    }

    public String getChargerName() {
        return chargerName;
    }

    public void setChargerName(String chargerName) {
        this.chargerName = chargerName;
    }

    public ChargerType getChargerType() {
        return chargerType;
    }

    public void setChargerType(ChargerType chargerType) {
        this.chargerType = chargerType;
    }

    public String getConnectorType() {
        return connectorType;
    }

    public void setConnectorType(String connectorType) {
        this.connectorType = connectorType;
    }

    public BigDecimal getPowerCapacityKw() {
        return powerCapacityKw;
    }

    public void setPowerCapacityKw(BigDecimal powerCapacityKw) {
        this.powerCapacityKw = powerCapacityKw;
    }

    public BigDecimal getPricePerKwh() {
        return pricePerKwh;
    }

    public void setPricePerKwh(BigDecimal pricePerKwh) {
        this.pricePerKwh = pricePerKwh;
    }

    public ChargerStatus getStatus() {
        return status;
    }

    public void setStatus(ChargerStatus status) {
        this.status = status;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }
}
