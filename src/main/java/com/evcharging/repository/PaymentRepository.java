package com.evcharging.repository;

import com.evcharging.entity.Payment;
import com.evcharging.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByInvoiceCodeIgnoreCase(String invoiceCode);

    Optional<Payment> findByChargingSessionId(Long sessionId);

    @Query("SELECT p FROM Payment p " +
           "JOIN FETCH p.user " +
           "JOIN FETCH p.booking b " +
           "JOIN FETCH p.chargingSession cs " +
           "JOIN FETCH cs.station " +
           "JOIN FETCH cs.charger " +
           "WHERE p.id = :id")
    Optional<Payment> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT p FROM Payment p " +
           "JOIN FETCH p.user " +
           "JOIN FETCH p.booking " +
           "JOIN FETCH p.chargingSession cs " +
           "JOIN FETCH cs.station " +
           "JOIN FETCH cs.charger " +
           "WHERE p.user.id = :userId " +
           "ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("SELECT p FROM Payment p " +
           "JOIN FETCH p.user " +
           "JOIN FETCH p.booking " +
           "JOIN FETCH p.chargingSession cs " +
           "JOIN FETCH cs.station " +
           "JOIN FETCH cs.charger " +
           "ORDER BY p.createdAt DESC")
    List<Payment> findAllWithDetails();

    @Query("SELECT COALESCE(SUM(p.totalAmount), 0) FROM Payment p WHERE p.paymentStatus = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") PaymentStatus status);

    @Query("SELECT COALESCE(SUM(p.totalAmount), 0) FROM Payment p WHERE p.user.id = :userId AND p.paymentStatus = :status")
    BigDecimal sumTotalAmountByUserAndStatus(@Param("userId") Long userId, @Param("status") PaymentStatus status);

    long countByPaymentStatus(PaymentStatus status);
}
