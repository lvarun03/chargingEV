package com.evcharging.controller;

import com.evcharging.entity.ChargerStatus;
import com.evcharging.service.ChargingService;
import com.evcharging.service.StationService;
import com.evcharging.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final StationService stationService;
    private final UserService userService;
    private final ChargingService chargingService;

    public HomeController(StationService stationService,
                          UserService userService,
                          ChargingService chargingService) {
        this.stationService = stationService;
        this.userService = userService;
        this.chargingService = chargingService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("totalStations", stationService.countStations());
        model.addAttribute("availableChargers", stationService.countChargersByStatus(ChargerStatus.AVAILABLE));
        model.addAttribute("totalChargers", stationService.countChargers());
        model.addAttribute("totalCustomers", userService.countCustomers());
        model.addAttribute("activeSessions", chargingService.countActiveSessions());
        model.addAttribute("featuredStations", stationService.findAllStations().stream().limit(6).toList());
        model.addAttribute("cities", stationService.findAllCities());
        return "index";
    }
}
