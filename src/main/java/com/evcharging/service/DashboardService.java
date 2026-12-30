package com.evcharging.service;

import com.evcharging.dto.AdminDashboardDto;
import com.evcharging.dto.CustomerDashboardDto;

public interface DashboardService {

    CustomerDashboardDto getCustomerDashboard(Long userId);

    AdminDashboardDto getAdminDashboard();
}
