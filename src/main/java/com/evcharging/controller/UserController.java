package com.evcharging.controller;

import com.evcharging.dto.UserRegistrationDto;
import com.evcharging.entity.User;
import com.evcharging.exception.DuplicateResourceException;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.service.DashboardService;
import com.evcharging.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private final UserService userService;
    private final DashboardService dashboardService;

    public UserController(UserService userService, DashboardService dashboardService) {
        this.userService = userService;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("registrationDto")) {
            model.addAttribute("registrationDto", new UserRegistrationDto());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerCustomer(@Valid @ModelAttribute("registrationDto") UserRegistrationDto dto,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            userService.registerCustomer(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully! Please sign in with your email and password.");
            return "redirect:/login";
        } catch (DuplicateResourceException | InvalidOperationException ex) {
            bindingResult.reject("registrationError", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String customerLogin() {
        return "login";
    }

    @GetMapping("/admin/login")
    public String adminLogin() {
        return "admin-login";
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        model.addAttribute("dashboard", dashboardService.getCustomerDashboard(user.getId()));
        model.addAttribute("activePage", "dashboard");
        return "customer/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        model.addAttribute("user", user);
        model.addAttribute("dashboard", dashboardService.getCustomerDashboard(user.getId()));
        model.addAttribute("activePage", "profile");
        return "customer/profile";
    }
}
