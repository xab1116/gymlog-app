package com.gymlog.util;

import java.math.BigDecimal;
import java.time.Duration;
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

    /** A kg value shown in the chosen unit, without the unit: "1,234.56" (kg) or "2,721.9" (lb). */
    public static String weight(BigDecimal kg) {
        BigDecimal v = Units.fromKg(kg, Units.current());
        return Units.current() == Units.WeightUnit.KG ? String.format("%,.2f", v) : String.format("%,.1f", v);
    }

    /** The same with the unit: "60.00 kg" or "132.3 lb". */
    public static String weightWithUnit(BigDecimal kg) {
        return weight(kg) + " " + Units.label();
    }

    /** A kg value for a text field, in the chosen unit and without separators: "62.5" or "135". */
    public static String weightInput(BigDecimal kg) {
        return Units.fromKg(kg, Units.current()).stripTrailingZeros().toPlainString();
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

    /** How long a workout took: "1 h 05 min", "42 min", "< 1 min", or "-" when unknown. */
    public static String duration(Duration d) {
        if (d == null || d.isNegative()) {
            return "-";
        }
        long minutes = d.toMinutes();
        if (minutes < 1) {
            return "< 1 min";
        }
        return minutes < 60 ? minutes + " min" : String.format("%d h %02d min", minutes / 60, minutes % 60);
    }

    /** A running clock: "0:42", "12:05", "1:03:27". */
    public static String clock(Duration d) {
        if (d == null || d.isNegative()) {
            return "0:00";
        }
        long s = d.getSeconds();
        return s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
                : String.format("%d:%02d", s / 60, s % 60);
    }
}
