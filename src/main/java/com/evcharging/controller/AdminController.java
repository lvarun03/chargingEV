package com.evcharging.controller;

import com.evcharging.dto.ChargerFormDto;
import com.evcharging.dto.StationFormDto;
import com.evcharging.entity.*;
import com.evcharging.exception.DuplicateResourceException;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final StationService stationService;
    private final UserService userService;
    private final BookingService bookingService;
    private final ChargingService chargingService;
    private final PaymentService paymentService;

    public AdminController(DashboardService dashboardService,
                           StationService stationService,
                           UserService userService,
                           BookingService bookingService,
                           ChargingService chargingService,
                           PaymentService paymentService) {
        this.dashboardService = dashboardService;
        this.stationService = stationService;
        this.userService = userService;
        this.bookingService = bookingService;
        this.chargingService = chargingService;
        this.paymentService = paymentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("dashboard", dashboardService.getAdminDashboard());
        model.addAttribute("activePage", "admin-dashboard");
        return "admin/dashboard";
    }

    // --- Station Management ---

    @GetMapping("/stations")
    public String manageStations(Model model) {
        model.addAttribute("stations", stationService.findAllStations());
        model.addAttribute("activePage", "admin-stations");
        return "admin/stations";
    }

    @GetMapping("/stations/new")
    public String newStationForm(Model model) {
        model.addAttribute("stationForm", new StationFormDto());
        model.addAttribute("chargerTypes", ChargerType.values());
        model.addAttribute("statuses", StationStatus.values());
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "admin-stations");
        return "admin/station-form";
    }

    @PostMapping("/stations/new")
    public String createStation(@Valid @ModelAttribute("stationForm") StationFormDto dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("chargerTypes", ChargerType.values());
            model.addAttribute("statuses", StationStatus.values());
            model.addAttribute("isEdit", false);
            return "admin/station-form";
        }
        try {
            ChargingStation created = stationService.createStation(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Station '" + created.getName() + "' added successfully with " + created.getTotalChargers() + " charger(s).");
            return "redirect:/admin/stations";
        } catch (DuplicateResourceException ex) {
            bindingResult.rejectValue("stationCode", "duplicate", ex.getMessage());
            model.addAttribute("chargerTypes", ChargerType.values());
            model.addAttribute("statuses", StationStatus.values());
            model.addAttribute("isEdit", false);
            return "admin/station-form";
        }
    }

    @GetMapping("/stations/{id}/edit")
    public String editStationForm(@PathVariable Long id, Model model) {
        ChargingStation s = stationService.findByIdWithChargers(id);
        StationFormDto dto = new StationFormDto();
        dto.setId(s.getId());
        dto.setStationCode(s.getStationCode());
        dto.setName(s.getName());
        dto.setAddress(s.getAddress());
        dto.setCity(s.getCity());
        dto.setState(s.getState());
        dto.setChargerType(s.getChargerType());
        dto.setChargingCapacityKw(s.getChargingCapacityKw());
        dto.setPricePerKwh(s.getPricePerKwh());
        dto.setStatus(s.getStatus());
        dto.setOpeningHours(s.getOpeningHours());
        dto.setAmenities(s.getAmenities());
        dto.setDescription(s.getDescription());
        dto.setInitialChargers(0);

        model.addAttribute("stationForm", dto);
        model.addAttribute("chargerTypes", ChargerType.values());
        model.addAttribute("statuses", StationStatus.values());
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "admin-stations");
        return "admin/station-form";
    }

    @PostMapping("/stations/{id}/edit")
    public String updateStation(@PathVariable Long id,
                                @Valid @ModelAttribute("stationForm") StationFormDto dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            model.addAttribute("chargerTypes", ChargerType.values());
            model.addAttribute("statuses", StationStatus.values());
            model.addAttribute("isEdit", true);
            return "admin/station-form";
        }
        try {
            ChargingStation updated = stationService.updateStation(id, dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Station '" + updated.getName() + "' updated successfully.");
            return "redirect:/admin/stations";
        } catch (DuplicateResourceException ex) {
            bindingResult.rejectValue("stationCode", "duplicate", ex.getMessage());
            model.addAttribute("chargerTypes", ChargerType.values());
            model.addAttribute("statuses", StationStatus.values());
            model.addAttribute("isEdit", true);
            return "admin/station-form";
        }
    }

    @PostMapping("/stations/{id}/delete")
    public String deleteStation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            stationService.deleteStationSafely(id);
            redirectAttributes.addFlashAttribute("successMessage", "Station deleted successfully.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/stations";
    }

    // --- Charger Management ---

    @GetMapping("/chargers")
    public String manageChargers(Model model) {
        model.addAttribute("chargers", stationService.findAllChargers());
        model.addAttribute("stations", stationService.findAllStations());
        model.addAttribute("chargerTypes", ChargerType.values());
        model.addAttribute("chargerStatuses", ChargerStatus.values());
        if (!model.containsAttribute("chargerForm")) {
            model.addAttribute("chargerForm", new ChargerFormDto());
        }
        model.addAttribute("activePage", "admin-chargers");
        return "admin/chargers";
    }

    @PostMapping("/chargers/add")
    public String addCharger(@Valid @ModelAttribute("chargerForm") ChargerFormDto dto,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please fill in all required charger details correctly.");
            return "redirect:/admin/chargers";
        }
        try {
            Charger c = stationService.addCharger(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Charger " + c.getChargerCode() + " added successfully.");
        } catch (DuplicateResourceException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/chargers";
    }

    @PostMapping("/chargers/{id}/status")
    public String updateChargerStatus(@PathVariable Long id,
                                      @RequestParam ChargerStatus status,
                                      RedirectAttributes redirectAttributes) {
        try {
            Charger c = stationService.updateChargerStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Charger " + c.getChargerCode() + " status updated to " + status.getDisplayName() + ".");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/chargers";
    }

    @PostMapping("/chargers/{id}/delete")
    public String deleteCharger(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            stationService.deleteChargerSafely(id);
            redirectAttributes.addFlashAttribute("successMessage", "Charger deleted successfully.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/chargers";
    }

    // --- Customers, Bookings, Sessions, Payments ---

    @GetMapping("/customers")
    public String manageCustomers(Model model) {
        List<User> customers = userService.findAllCustomers();
        Map<Long, Long> bookingCounts = new LinkedHashMap<>();
        Map<Long, java.math.BigDecimal> spendTotals = new LinkedHashMap<>();
        for (User u : customers) {
            bookingCounts.put(u.getId(), bookingService.countByUser(u.getId()));
            spendTotals.put(u.getId(), paymentService.getTotalExpenditureForUser(u.getId()));
        }
        model.addAttribute("customers", customers);
        model.addAttribute("bookingCounts", bookingCounts);
        model.addAttribute("spendTotals", spendTotals);
        model.addAttribute("activePage", "admin-customers");
        return "admin/customers";
    }

    @GetMapping("/bookings")
    public String manageBookings(@RequestParam(required = false) BookingStatus status, Model model) {
        model.addAttribute("bookings", bookingService.findAllBookings(status));
        model.addAttribute("statuses", BookingStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("activePage", "admin-bookings");
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/status")
    public String updateBookingStatus(@PathVariable Long id,
                                      @RequestParam BookingStatus status,
                                      RedirectAttributes redirectAttributes) {
        bookingService.updateBookingStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Booking status updated to " + status.getDisplayName() + ".");
        return "redirect:/admin/bookings";
    }

    @GetMapping("/sessions")
    public String monitorSessions(Model model) {
        model.addAttribute("sessions", chargingService.findAllSessions());
        model.addAttribute("activeCount", chargingService.countActiveSessions());
        model.addAttribute("activePage", "admin-sessions");
        return "admin/sessions";
    }

    @PostMapping("/sessions/{id}/stop")
    public String forceStopSession(@PathVariable Long id, Authentication auth, RedirectAttributes redirectAttributes) {
        User admin = userService.findByEmail(auth.getName());
        chargingService.stopCharging(id, admin.getId(), true);
        redirectAttributes.addFlashAttribute("successMessage", "Charging session stopped and bill generated.");
        return "redirect:/admin/sessions";
    }

    @GetMapping("/payments")
    public String viewPayments(Model model) {
        model.addAttribute("payments", paymentService.findAllPayments());
        model.addAttribute("totalRevenue", paymentService.getTotalRevenue());
        model.addAttribute("pendingCount", paymentService.countPendingPayments());
        model.addAttribute("activePage", "admin-payments");
        return "admin/payments";
    }
}
