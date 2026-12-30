package com.evcharging.service;

import com.evcharging.dto.ChargingStatusDto;
import com.evcharging.entity.ChargingSession;

import java.util.List;

public interface ChargingService {

    ChargingSession startCharging(Long bookingId, Long userId, boolean isAdmin);

    ChargingSession stopCharging(Long sessionId, Long userId, boolean isAdmin);

    ChargingStatusDto getLiveStatus(Long sessionId, Long userId, boolean isAdmin);

    ChargingSession findByIdWithDetails(Long sessionId);

    List<ChargingSession> findSessionsForUser(Long userId);

    List<ChargingSession> findAllSessions();

    long countActiveSessions();

    long countActiveSessionsForUser(Long userId);

    void advanceSimulationTick(Long sessionId);
}
