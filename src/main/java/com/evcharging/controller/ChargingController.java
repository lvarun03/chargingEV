package com.evcharging.controller;

import com.evcharging.dto.ApiResponse;
import com.evcharging.dto.ChargingStatusDto;
import com.evcharging.entity.ChargingSession;
import com.evcharging.entity.Payment;
import com.evcharging.entity.Role;
import com.evcharging.entity.User;
import com.evcharging.exception.ChargingException;
import com.evcharging.service.ChargingService;
import com.evcharging.service.PaymentService;
import com.evcharging.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ChargingController {

    private final ChargingService chargingService;
    private final PaymentService paymentService;
    private final UserService userService;

    public ChargingController(ChargingService chargingService,
                              PaymentService paymentService,
                              UserService userService) {
        this.chargingService = chargingService;
        this.paymentService = paymentService;
        this.userService = userService;
    }

    @PostMapping("/charging/start/{bookingId}")
    public String startCharging(@PathVariable Long bookingId,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(auth.getName());
        try {
            ChargingSession session = chargingService.startCharging(bookingId, user.getId(), user.getRole() == Role.ADMIN);
            return "redirect:/charging/session/" + session.getId();
        } catch (ChargingException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/bookings";
        }
    }

    @GetMapping("/charging/session/{sessionId}")
    public String activeSessionPage(@PathVariable Long sessionId, Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        ChargingSession session = chargingService.findByIdWithDetails(sessionId);
        if (user.getRole() != Role.ADMIN && !session.getUser().getId().equals(user.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Not authorized to view this session.");
        }
        model.addAttribute("sessionObj", session);
        model.addAttribute("activePage", "charging");
        return "charging/active";
    }

    @PostMapping("/charging/stop/{sessionId}")
    public String stopCharging(@PathVariable Long sessionId,
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(auth.getName());
        ChargingSession stopped = chargingService.stopCharging(sessionId, user.getId(), user.getRole() == Role.ADMIN);
        Payment invoice = paymentService.findBySessionId(stopped.getId());
        redirectAttributes.addFlashAttribute("successMessage",
                "Charging session stopped. Your invoice " + invoice.getInvoiceCode() + " has been generated automatically!");
        return "redirect:/payments/invoice/" + invoice.getId();
    }

    @GetMapping("/charging/history")
    public String chargingHistory(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        model.addAttribute("sessions", chargingService.findSessionsForUser(user.getId()));
        model.addAttribute("activePage", "history");
        return "charging/history";
    }

    // --- REST APIs for real-time Java simulation polling ---

    @GetMapping("/api/charging/status/{sessionId}")
    @ResponseBody
    public ResponseEntity<ApiResponse<ChargingStatusDto>> getLiveStatus(@PathVariable Long sessionId,
                                                                        Authentication auth) {
        User user = userService.findByEmail(auth.getName());
        ChargingStatusDto status = chargingService.getLiveStatus(sessionId, user.getId(), user.getRole() == Role.ADMIN);
        return ResponseEntity.ok(ApiResponse.ok("Live charging status", status));
    }

    @PostMapping("/api/charging/stop/{sessionId}")
    @ResponseBody
    public ResponseEntity<ApiResponse<ChargingStatusDto>> apiStopCharging(@PathVariable Long sessionId,
                                                                          Authentication auth) {
        User user = userService.findByEmail(auth.getName());
        chargingService.stopCharging(sessionId, user.getId(), user.getRole() == Role.ADMIN);
        ChargingStatusDto status = chargingService.getLiveStatus(sessionId, user.getId(), user.getRole() == Role.ADMIN);
        return ResponseEntity.ok(ApiResponse.ok("Charging session stopped and bill generated", status));
    }
}
