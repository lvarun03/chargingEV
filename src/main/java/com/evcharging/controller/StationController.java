package com.evcharging.controller;

import com.evcharging.dto.ApiResponse;
import com.evcharging.entity.Charger;
import com.evcharging.entity.ChargerType;
import com.evcharging.entity.ChargingStation;
import com.evcharging.service.StationService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class StationController {

    private final StationService stationService;

    public StationController(StationService stationService) {
        this.stationService = stationService;
    }

    @GetMapping("/stations")
    public String listStations(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String city,
                               @RequestParam(required = false) ChargerType chargerType,
                               Model model) {
        List<ChargingStation> stations = stationService.searchStations(keyword, city, chargerType);
        model.addAttribute("stations", stations);
        model.addAttribute("cities", stationService.findAllCities());
        model.addAttribute("chargerTypes", ChargerType.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCity", city);
        model.addAttribute("selectedType", chargerType);
        model.addAttribute("activePage", "stations");
        return "stations/list";
    }

    @GetMapping("/stations/{id}")
    public String stationDetails(@PathVariable Long id, Model model) {
        ChargingStation station = stationService.findByIdWithChargers(id);
        model.addAttribute("station", station);
        model.addAttribute("activePage", "stations");
        return "stations/detail";
    }

    // --- REST API Endpoints for dynamic UI & documentation ---

    @GetMapping("/api/stations")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> apiListStations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) ChargerType chargerType) {
        List<Map<String, Object>> payload = stationService.searchStations(keyword, city, chargerType).stream()
                .map(s -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", s.getId());
                    map.put("stationCode", s.getStationCode());
                    map.put("name", s.getName());
                    map.put("address", s.getAddress());
                    map.put("city", s.getCity());
                    map.put("state", s.getState());
                    map.put("chargerType", s.getChargerType().name());
                    map.put("chargingCapacityKw", s.getChargingCapacityKw());
                    map.put("pricePerKwh", s.getPricePerKwh());
                    map.put("totalChargers", s.getTotalChargers());
                    map.put("availableChargers", s.getAvailableChargersCount());
                    map.put("status", s.getStatus().name());
                    return map;
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Stations retrieved", payload));
    }

    @GetMapping("/api/stations/{stationId}/chargers")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> apiStationChargers(@PathVariable Long stationId) {
        List<Charger> chargers = stationService.findChargersByStation(stationId);
        List<Map<String, Object>> payload = chargers.stream()
                .map(c -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("id", c.getId());
                    map.put("chargerCode", c.getChargerCode());
                    map.put("chargerName", c.getChargerName());
                    map.put("chargerType", c.getChargerType().name());
                    map.put("chargerTypeLabel", c.getChargerType().getDisplayName());
                    map.put("connectorType", c.getConnectorType());
                    map.put("powerCapacityKw", c.getPowerCapacityKw());
                    map.put("pricePerKwh", c.getPricePerKwh());
                    map.put("status", c.getStatus().name());
                    return map;
                })
                .toList();
        return ResponseEntity.ok(ApiResponse.ok("Chargers retrieved", payload));
    }
}
