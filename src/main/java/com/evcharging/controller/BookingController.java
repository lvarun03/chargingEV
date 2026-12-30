package com.evcharging.controller;

import com.evcharging.dto.ApiResponse;
import com.evcharging.dto.BookingRequestDto;
import com.evcharging.entity.Booking;
import com.evcharging.entity.Role;
import com.evcharging.entity.User;
import com.evcharging.exception.BookingConflictException;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.service.BookingService;
import com.evcharging.service.StationService;
import com.evcharging.service.UserService;
import com.evcharging.util.TimeSlotUtil;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class BookingController {

    private final BookingService bookingService;
    private final StationService stationService;
    private final UserService userService;

    public BookingController(BookingService bookingService,
                             StationService stationService,
                             UserService userService) {
        this.bookingService = bookingService;
        this.stationService = stationService;
        this.userService = userService;
    }

    @GetMapping("/bookings")
    public String myBookings(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        model.addAttribute("bookings", bookingService.findBookingsForUser(user.getId()));
        model.addAttribute("activePage", "bookings");
        return "bookings/list";
    }

    @GetMapping("/bookings/new")
    public String newBookingForm(@RequestParam(required = false) Long stationId,
                                 @RequestParam(required = false) Long chargerId,
                                 Model model) {
        BookingRequestDto dto = new BookingRequestDto();
        dto.setBookingDate(LocalDate.now());
        if (stationId != null) {
            dto.setStationId(stationId);
        }
        if (chargerId != null) {
            dto.setChargerId(chargerId);
        }
        populateBookingFormModel(model, dto);
        return "bookings/create";
    }

    @PostMapping("/bookings/new")
    public String createBooking(@Valid @ModelAttribute("bookingRequest") BookingRequestDto dto,
                                BindingResult bindingResult,
                                Authentication auth,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateBookingFormModel(model, dto);
            return "bookings/create";
        }
        User user = userService.findByEmail(auth.getName());
        try {
            Booking saved = bookingService.createBooking(dto, user.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Booking confirmed! Your Booking ID is " + saved.getBookingCode());
            return "redirect:/bookings/confirm/" + saved.getId();
        } catch (BookingConflictException | InvalidOperationException ex) {
            bindingResult.reject("bookingError", ex.getMessage());
            populateBookingFormModel(model, dto);
            return "bookings/create";
        }
    }

    @GetMapping("/bookings/confirm/{id}")
    public String bookingConfirmation(@PathVariable Long id, Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        Booking booking = bookingService.findByIdForUser(id, user.getId(), user.getRole() == Role.ADMIN);
        model.addAttribute("booking", booking);
        model.addAttribute("activePage", "bookings");
        return "bookings/confirmation";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(auth.getName());
        try {
            Booking cancelled = bookingService.cancelBooking(id, user.getId(), user.getRole() == Role.ADMIN);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Booking " + cancelled.getBookingCode() + " has been cancelled.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return user.getRole() == Role.ADMIN ? "redirect:/admin/bookings" : "redirect:/bookings";
    }

    @GetMapping("/api/bookings/slots")
    @ResponseBody
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSlotAvailability(
            @RequestParam Long chargerId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<String> booked = bookingService.getBookedSlotsForCharger(chargerId, date);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("allSlots", TimeSlotUtil.getAvailableTimeSlots());
        data.put("bookedSlots", booked);
        return ResponseEntity.ok(ApiResponse.ok("Slot availability fetched", data));
    }

    private void populateBookingFormModel(Model model, BookingRequestDto dto) {
        model.addAttribute("bookingRequest", dto);
        model.addAttribute("stations", stationService.findAllStations());
        model.addAttribute("timeSlots", TimeSlotUtil.getAvailableTimeSlots());
        model.addAttribute("minDate", LocalDate.now());
        if (dto.getStationId() != null) {
            model.addAttribute("chargers", stationService.findChargersByStation(dto.getStationId()));
        } else {
            model.addAttribute("chargers", List.of());
        }
        if (dto.getChargerId() != null && dto.getBookingDate() != null) {
            model.addAttribute("bookedSlots", bookingService.getBookedSlotsForCharger(dto.getChargerId(), dto.getBookingDate()));
        } else {
            model.addAttribute("bookedSlots", List.of());
        }
        model.addAttribute("activePage", "book");
    }
}
