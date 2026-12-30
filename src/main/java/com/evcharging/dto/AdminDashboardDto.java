package com.evcharging.dto;

import com.evcharging.entity.ChargingSession;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AdminDashboardDto {

    private long totalUsers;
    private long totalStations;
    private long totalChargers;
    private long availableChargers;
    private long occupiedChargers;
    private long maintenanceChargers;
    private long activeSessions;
    private long totalBookings;
    private long completedBookings;
    private long pendingPayments;
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private List<ChargingSession> recentSessions;
    private Map<String, Long> bookingsByStatus;
    private Map<String, BigDecimal> revenueByStation;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalStations() { return totalStations; }
    public void setTotalStations(long totalStations) { this.totalStations = totalStations; }
    public long getTotalChargers() { return totalChargers; }
    public void setTotalChargers(long totalChargers) { this.totalChargers = totalChargers; }
    public long getAvailableChargers() { return availableChargers; }
    public void setAvailableChargers(long availableChargers) { this.availableChargers = availableChargers; }
    public long getOccupiedChargers() { return occupiedChargers; }
    public void setOccupiedChargers(long occupiedChargers) { this.occupiedChargers = occupiedChargers; }
    public long getMaintenanceChargers() { return maintenanceChargers; }
    public void setMaintenanceChargers(long maintenanceChargers) { this.maintenanceChargers = maintenanceChargers; }
    public long getActiveSessions() { return activeSessions; }
    public void setActiveSessions(long activeSessions) { this.activeSessions = activeSessions; }
    public long getTotalBookings() { return totalBookings; }
    public void setTotalBookings(long totalBookings) { this.totalBookings = totalBookings; }
    public long getCompletedBookings() { return completedBookings; }
    public void setCompletedBookings(long completedBookings) { this.completedBookings = completedBookings; }
    public long getPendingPayments() { return pendingPayments; }
    public void setPendingPayments(long pendingPayments) { this.pendingPayments = pendingPayments; }
    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
    public List<ChargingSession> getRecentSessions() { return recentSessions; }
    public void setRecentSessions(List<ChargingSession> recentSessions) { this.recentSessions = recentSessions; }
    public Map<String, Long> getBookingsByStatus() { return bookingsByStatus; }
    public void setBookingsByStatus(Map<String, Long> bookingsByStatus) { this.bookingsByStatus = bookingsByStatus; }
    public Map<String, BigDecimal> getRevenueByStation() { return revenueByStation; }
    public void setRevenueByStation(Map<String, BigDecimal> revenueByStation) { this.revenueByStation = revenueByStation; }
}
