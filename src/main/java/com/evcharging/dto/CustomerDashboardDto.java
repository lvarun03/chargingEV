package com.evcharging.dto;

import com.evcharging.entity.Booking;
import com.evcharging.entity.ChargingSession;

import java.math.BigDecimal;
import java.util.List;

public class CustomerDashboardDto {

    private long totalStations;
    private long totalChargers;
    private long availableChargers;
    private long occupiedChargers;
    private long totalBookings;
    private long activeSessions;
    private BigDecimal totalExpenditure = BigDecimal.ZERO;
    private BigDecimal totalEnergyKwh = BigDecimal.ZERO;
    private List<ChargingSession> recentSessions;
    private List<Booking> upcomingBookings;

    public long getTotalStations() { return totalStations; }
    public void setTotalStations(long totalStations) { this.totalStations = totalStations; }
    public long getTotalChargers() { return totalChargers; }
    public void setTotalChargers(long totalChargers) { this.totalChargers = totalChargers; }
    public long getAvailableChargers() { return availableChargers; }
    public void setAvailableChargers(long availableChargers) { this.availableChargers = availableChargers; }
    public long getOccupiedChargers() { return occupiedChargers; }
    public void setOccupiedChargers(long occupiedChargers) { this.occupiedChargers = occupiedChargers; }
    public long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }
    public long getActiveSessions() { return activeSessions; }
    public void setActiveSessions(long activeSessions) { this.activeSessions = activeSessions; }
    public BigDecimal getTotalExpenditure() { return totalExpenditure; }
    public void setTotalExpenditure(BigDecimal totalExpenditure) { this.totalExpenditure = totalExpenditure; }
    public BigDecimal getTotalEnergyKwh() { return totalEnergyKwh; }
    public void setTotalEnergyKwh(BigDecimal totalEnergyKwh) { this.totalEnergyKwh = totalEnergyKwh; }
    public List<ChargingSession> getRecentSessions() { return recentSessions; }
    public void setRecentSessions(List<ChargingSession> recentSessions) { this.recentSessions = recentSessions; }
    public List<Booking> getUpcomingBookings() { return upcomingBookings; }
    public void setUpcomingBookings(List<Booking> upcomingBookings) { this.upcomingBookings = upcomingBookings; }
}
