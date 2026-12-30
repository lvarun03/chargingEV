package com.evcharging.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Generates unique human-readable identifiers for bookings, sessions, invoices, and receipts.
 */
public final class CodeGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private CodeGenerator() {
    }

    public static String generateBookingCode() {
        return generate("EVB");
    }

    public static String generateSessionCode() {
        return generate("SES");
    }

    public static String generateInvoiceCode() {
        return generate("INV");
    }

    public static String generateReceiptCode() {
        return generate("RCP");
    }

    public static String generateTransactionRef(String method) {
        String datePart = LocalDate.now().format(DATE_FMT);
        int rand = 100000 + RANDOM.nextInt(900000);
        return "SIM-" + method + "-" + datePart + "-" + rand;
    }

    private static String generate(String prefix) {
        String datePart = LocalDate.now().format(DATE_FMT);
        int rand = 1000 + RANDOM.nextInt(9000);
        long suffix = System.nanoTime() % 100;
        return String.format("%s-%s-%04d%02d", prefix, datePart, rand, Math.abs(suffix));
    }
}
