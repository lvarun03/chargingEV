package com.evcharging.service.impl;

import com.evcharging.dto.PaymentRequestDto;
import com.evcharging.entity.ChargingSession;
import com.evcharging.entity.Payment;
import com.evcharging.entity.PaymentStatus;
import com.evcharging.exception.InvalidOperationException;
import com.evcharging.exception.ResourceNotFoundException;
import com.evcharging.repository.PaymentRepository;
import com.evcharging.service.PaymentService;
import com.evcharging.util.CodeGenerator;
import com.evcharging.util.EnergyCalculator;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public Payment generateBillForSession(ChargingSession session) {
        return paymentRepository.findByChargingSessionId(session.getId())
                .orElseGet(() -> {
                    BigDecimal energy = session.getEnergyConsumedKwh();
                    BigDecimal price = session.getPricePerKwh();
                    BigDecimal total = EnergyCalculator.calculateCost(energy, price);

                    Payment payment = new Payment();
                    payment.setInvoiceCode(CodeGenerator.generateInvoiceCode());
                    payment.setChargingSession(session);
                    payment.setUser(session.getUser());
                    payment.setBooking(session.getBooking());
                    payment.setEnergyConsumedKwh(energy);
                    payment.setPricePerKwh(price);
                    payment.setTotalAmount(total);
                    payment.setPaymentStatus(PaymentStatus.PENDING);
                    return paymentRepository.save(payment);
                });
    }

    @Override
    @Transactional
    public Payment processPayment(Long paymentId, PaymentRequestDto dto, Long userId, boolean isAdmin) {
        Payment payment = findByIdForUser(paymentId, userId, isAdmin);
        if (payment.getPaymentStatus() == PaymentStatus.PAID) {
            throw new InvalidOperationException("Invoice " + payment.getInvoiceCode() + " has already been paid.");
        }

        // Simulated demo payment confirmation (no real gateway or card data collected)
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setReceiptCode(CodeGenerator.generateReceiptCode());
        payment.setTransactionRef(CodeGenerator.generateTransactionRef(dto.getPaymentMethod().name()));
        payment.setPaidAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public Payment findByIdWithDetails(Long paymentId) {
        return paymentRepository.findByIdWithDetails(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment invoice not found with ID: " + paymentId));
    }

    @Override
    @Transactional(readOnly = true)
    public Payment findByIdForUser(Long paymentId, Long userId, boolean isAdmin) {
        Payment payment = findByIdWithDetails(paymentId);
        if (!isAdmin && !payment.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("You are not authorized to access this invoice.");
        }
        return payment;
    }

    @Override
    @Transactional(readOnly = true)
    public Payment findBySessionId(Long sessionId) {
        return paymentRepository.findByChargingSessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("No invoice generated for session ID: " + sessionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findPaymentsForUser(Long userId) {
        return paymentRepository.findByUserIdWithDetails(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Payment> findAllPayments() {
        return paymentRepository.findAllWithDetails();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalRevenue() {
        BigDecimal total = paymentRepository.sumTotalAmountByStatus(PaymentStatus.PAID);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalExpenditureForUser(Long userId) {
        BigDecimal total = paymentRepository.sumTotalAmountByUserAndStatus(userId, PaymentStatus.PAID);
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    @Transactional(readOnly = true)
    public long countPendingPayments() {
        return paymentRepository.countByPaymentStatus(PaymentStatus.PENDING);
    }
}
