package com.evcharging.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a live or completed EV charging simulation session.
 * IMPORTANT: Software simulation only; does not control physical EV hardware.
 */
@Entity
@Table(name = "charging_sessions", uniqueConstraints = {
    @UniqueConstraint(name = "uk_session_code", columnNames = "session_code"),
    @UniqueConstraint(name = "uk_session_booking", columnNames = "booking_id")
})
public class ChargingSession extends BaseEntity {

    @Column(name = "session_code", nullable = false, unique = true, length = 35)
    private String sessionCode;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_sessions_booking"))
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sessions_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "station_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sessions_station"))
    private ChargingStation station;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "charger_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sessions_charger"))
    private Charger charger;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "power_capacity_kw", nullable = false, precision = 7, scale = 2)
    private BigDecimal powerCapacityKw;

    @Column(name = "price_per_kwh", nullable = false, precision = 7, scale = 2)
    private BigDecimal pricePerKwh;

    @Column(name = "battery_capacity_kwh", nullable = false, precision = 7, scale = 2)
    private BigDecimal batteryCapacityKwh;

    @Column(name = "initial_soc_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal initialSocPercent;

    @Column(name = "current_soc_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal currentSocPercent;

    @Column(name = "simulated_duration_seconds", nullable = false)
    private Long simulatedDurationSeconds = 0L;

    @Column(name = "energy_consumed_kwh", nullable = false, precision = 10, scale = 4)
    private BigDecimal energyConsumedKwh = BigDecimal.ZERO;

    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "speed_multiplier", nullable = false)
    private Integer speedMultiplier = 60;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SessionStatus status = SessionStatus.IN_PROGRESS;

    @OneToOne(mappedBy = "chargingSession", fetch = FetchType.LAZY)
    private Payment payment;

    public ChargingSession() {
    }

    public String getFormattedDuration() {
        long totalSec = simulatedDurationSeconds == null ? 0L : simulatedDurationSeconds;
        long hours = totalSec / 3600;
        long minutes = (totalSec % 3600) / 60;
        long seconds = totalSec % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    // Getters and Setters
    public String getSessionCode() {
        return sessionCode;
    }

    public void setSessionCode(String sessionCode) {
        this.sessionCode = sessionCode;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ChargingStation getStation() {
        return station;
    }

    public void setStation(ChargingStation station) {
        this.station = station;
    }

    public Charger getCharger() {
        return charger;
    }

    public void setCharger(Charger charger) {
        this.charger = charger;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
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

    public BigDecimal getBatteryCapacityKwh() {
        return batteryCapacityKwh;
    }

    public void setBatteryCapacityKwh(BigDecimal batteryCapacityKwh) {
        this.batteryCapacityKwh = batteryCapacityKwh;
    }

    public BigDecimal getInitialSocPercent() {
        return initialSocPercent;
    }

    public void setInitialSocPercent(BigDecimal initialSocPercent) {
        this.initialSocPercent = initialSocPercent;
    }

    public BigDecimal getCurrentSocPercent() {
        return currentSocPercent;
    }

    public void setCurrentSocPercent(BigDecimal currentSocPercent) {
        this.currentSocPercent = currentSocPercent;
    }

    public Long getSimulatedDurationSeconds() {
        return simulatedDurationSeconds;
    }

    public void setSimulatedDurationSeconds(Long simulatedDurationSeconds) {
        this.simulatedDurationSeconds = simulatedDurationSeconds;
    }

    public BigDecimal getEnergyConsumedKwh() {
        return energyConsumedKwh;
    }

    public void setEnergyConsumedKwh(BigDecimal energyConsumedKwh) {
        this.energyConsumedKwh = energyConsumedKwh;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public Integer getSpeedMultiplier() {
        return speedMultiplier;
    }

    public void setSpeedMultiplier(Integer speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }
}
