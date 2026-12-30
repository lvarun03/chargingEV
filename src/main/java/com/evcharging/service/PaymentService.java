package com.evcharging.service;

import com.evcharging.dto.PaymentRequestDto;
import com.evcharging.entity.ChargingSession;
import com.evcharging.entity.Payment;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentService {

    Payment generateBillForSession(ChargingSession session);

    Payment processPayment(Long paymentId, PaymentRequestDto dto, Long userId, boolean isAdmin);

    Payment findByIdWithDetails(Long paymentId);

    Payment findByIdForUser(Long paymentId, Long userId, boolean isAdmin);

    Payment findBySessionId(Long sessionId);

    List<Payment> findPaymentsForUser(Long userId);

    List<Payment> findAllPayments();

    BigDecimal getTotalRevenue();

    BigDecimal getTotalExpenditureForUser(Long userId);

    long countPendingPayments();
}
