package com.evcharging.util;

import java.util.List;

/**
 * Provides standardized 1-hour charging time slots for booking.
 */
public final class TimeSlotUtil {

    private static final List<String> TIME_SLOTS = List.of(
            "06:00-07:00",
            "07:00-08:00",
            "08:00-09:00",
            "09:00-10:00",
            "10:00-11:00",
            "11:00-12:00",
            "12:00-13:00",
            "13:00-14:00",
            "14:00-15:00",
            "15:00-16:00",
            "16:00-17:00",
            "17:00-18:00",
            "18:00-19:00",
            "19:00-20:00",
            "20:00-21:00",
            "21:00-22:00",
            "22:00-23:00"
    );

    private TimeSlotUtil() {
    }

    public static List<String> getAvailableTimeSlots() {
        return TIME_SLOTS;
    }

    public static boolean isValidSlot(String slot) {
        return slot != null && TIME_SLOTS.contains(slot);
    }
}
