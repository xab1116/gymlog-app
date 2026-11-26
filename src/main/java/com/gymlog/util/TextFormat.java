package com.gymlog.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * How numbers, counts, and dates are written on screen. Kept in one place so every screen
 * says it the same way. Used by the ui and report packages; it does no database work.
 */
public final class TextFormat {
    private TextFormat() {
    }

    /** plural(1, "set") = "1 set", plural(0, "set") = "0 sets", plural(1580, "rep") = "1,580 reps". */
    public static String plural(long count, String word) {
        return String.format("%,d", count) + " " + (count == 1 ? word : word + "s");
    }

    /** Weight or volume with thousands separators and 2 decimals: 1000000 -> "1,000,000.00". */
    public static String kg(BigDecimal value) {
        return String.format("%,.2f", value);
    }

    /** Big card numbers: full up to 999,999, then shortened so they always fit: 29025000 -> "29.0M". */
    public static String shortNumber(long value) {
        if (value < 1_000_000) {
            return String.format("%,d", value);
        }
        return String.format("%.1fM", value / 1_000_000.0);
    }

    /**
     * "Today", "Yesterday", or "N days ago" for the last 7 days (today and the 6 days before it),
     * then the normal yyyy-MM-dd date. Future dates also show the normal date.
     */
    public static String relativeDate(LocalDate date, LocalDate today) {
        long daysAgo = ChronoUnit.DAYS.between(date, today);
        if (daysAgo == 0) {
            return "Today";
        }
        if (daysAgo == 1) {
            return "Yesterday";
        }
        if (daysAgo >= 2 && daysAgo <= 6) {
            return daysAgo + " days ago";
        }
        return date.toString();                               // yyyy-MM-dd
    }

    /** "beginner" -> "Beginner". */
    public static String capitalize(String text) {
        return text == null || text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
