package com.evcharging.dto;

import java.math.BigDecimal;

public class ChargingStatusDto {

    private Long sessionId;
    private String sessionCode;
    private String bookingCode;
    private String stationName;
    private String chargerName;
    private String chargerType;
    private String status;
    private BigDecimal powerCapacityKw;
    private BigDecimal pricePerKwh;
    private BigDecimal batteryCapacityKwh;
    private BigDecimal initialSocPercent;
    private BigDecimal currentSocPercent;
    private Long simulatedDurationSeconds;
    private String formattedDuration;
    private BigDecimal energyConsumedKwh;
    private BigDecimal estimatedCost;
    private Integer speedMultiplier;
    private Long paymentId;
    private boolean finished;

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }
    public String getSessionCode() { return sessionCode; }
    public void setSessionCode(String sessionCode) { this.sessionCode = sessionCode; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }
    public String getChargerName() { return chargerName; }
    public void setChargerName(String chargerName) { this.chargerName = chargerName; }
    public String getChargerType() { return chargerType; }
    public void setChargerType(String chargerType) { this.chargerType = chargerType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getPowerCapacityKw() { return powerCapacityKw; }
    public void setPowerCapacityKw(BigDecimal powerCapacityKw) { this.powerCapacityKw = powerCapacityKw; }
    public BigDecimal getPricePerKwh() { return pricePerKwh; }
    public void setPricePerKwh(BigDecimal pricePerKwh) { this.pricePerKwh = pricePerKwh; }
    public BigDecimal getBatteryCapacityKwh() { return batteryCapacityKwh; }
    public void setBatteryCapacityKwh(BigDecimal batteryCapacityKwh) { this.batteryCapacityKwh = batteryCapacityKwh; }
    public BigDecimal getInitialSocPercent() { return initialSocPercent; }
    public void setInitialSocPercent(BigDecimal initialSocPercent) { this.initialSocPercent = initialSocPercent; }
    public BigDecimal getCurrentSocPercent() { return currentSocPercent; }
    public void setCurrentSocPercent(BigDecimal currentSocPercent) { this.currentSocPercent = currentSocPercent; }
    public Long getSimulatedDurationSeconds() { return simulatedDurationSeconds; }
    public void setSimulatedDurationSeconds(Long simulatedDurationSeconds) { this.simulatedDurationSeconds = simulatedDurationSeconds; }
    public String getFormattedDuration() { return formattedDuration; }
    public void setFormattedDuration(String formattedDuration) { this.formattedDuration = formattedDuration; }
    public BigDecimal getEnergyConsumedKwh() { return energyConsumedKwh; }
    public void setEnergyConsumedKwh(BigDecimal energyConsumedKwh) { this.energyConsumedKwh = energyConsumedKwh; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; }
    public Integer getSpeedMultiplier() { return speedMultiplier; }
    public void setSpeedMultiplier(Integer speedMultiplier) { this.speedMultiplier = speedMultiplier; }
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public boolean isFinished() { return finished; }
    public void setFinished(boolean finished) { this.finished = finished; }
}
