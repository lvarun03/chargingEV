package com.evcharging.controller;

import com.evcharging.dto.ApiResponse;
import com.evcharging.dto.PaymentRequestDto;
import com.evcharging.entity.Payment;
import com.evcharging.entity.PaymentMethod;
import com.evcharging.entity.Role;
import com.evcharging.entity.User;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.service.PaymentService;
import com.evcharging.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    public PaymentController(PaymentService paymentService, UserService userService) {
        this.paymentService = paymentService;
        this.userService = userService;
    }

    @GetMapping("/payments/session/{sessionId}")
    public String viewInvoiceBySession(@PathVariable Long sessionId) {
        Payment payment = paymentService.findBySessionId(sessionId);
        return "redirect:/payments/invoice/" + payment.getId();
    }

    @GetMapping("/payments/invoice/{paymentId}")
    public String viewInvoice(@PathVariable Long paymentId, Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        Payment payment = paymentService.findByIdForUser(paymentId, user.getId(), user.getRole() == Role.ADMIN);
        model.addAttribute("payment", payment);
        model.addAttribute("activePage", "history");
        return "payments/invoice";
    }

    @GetMapping("/payments/pay/{paymentId}")
    public String showPaymentPage(@PathVariable Long paymentId, Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        Payment payment = paymentService.findByIdForUser(paymentId, user.getId(), user.getRole() == Role.ADMIN);
        if (!model.containsAttribute("paymentRequest")) {
            model.addAttribute("paymentRequest", new PaymentRequestDto());
        }
        model.addAttribute("payment", payment);
        model.addAttribute("paymentMethods", PaymentMethod.values());
        model.addAttribute("activePage", "history");
        return "payments/pay";
    }

    @PostMapping("/payments/pay/{paymentId}")
    public String confirmPayment(@PathVariable Long paymentId,
                                 @Valid @ModelAttribute("paymentRequest") PaymentRequestDto dto,
                                 BindingResult bindingResult,
                                 Authentication auth,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(auth.getName());
        if (bindingResult.hasErrors()) {
            Payment payment = paymentService.findByIdForUser(paymentId, user.getId(), user.getRole() == Role.ADMIN);
            model.addAttribute("payment", payment);
            model.addAttribute("paymentMethods", PaymentMethod.values());
            return "payments/pay";
        }
        try {
            Payment paid = paymentService.processPayment(paymentId, dto, user.getId(), user.getRole() == Role.ADMIN);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Demo payment successful! Receipt ID: " + paid.getReceiptCode());
            return "redirect:/payments/receipt/" + paid.getId();
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/payments/invoice/" + paymentId;
        }
    }

    @GetMapping("/payments/receipt/{paymentId}")
    public String viewReceipt(@PathVariable Long paymentId, Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        Payment payment = paymentService.findByIdForUser(paymentId, user.getId(), user.getRole() == Role.ADMIN);
        model.addAttribute("payment", payment);
        model.addAttribute("activePage", "history");
        return "payments/receipt";
    }

    @GetMapping("/api/payments/my")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<Payment>>> myPaymentsApi(Authentication auth) {
        User user = userService.findByEmail(auth.getName());
        return ResponseEntity.ok(ApiResponse.ok("Payments retrieved", paymentService.findPaymentsForUser(user.getId())));
    }
}
