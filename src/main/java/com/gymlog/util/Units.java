package com.gymlog.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.prefs.Preferences;

/**
 * The weight unit the user sees and types: kilograms or pounds.
 * The database always stores kilograms; only what is shown and typed is converted, so switching the unit
 * never changes a saved number. The choice is remembered between runs (Java Preferences, per user).
 */
public final class Units {
    public enum WeightUnit {
        KG("kg"), LB("lb");

        private final String label;

        WeightUnit(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    /** 1 kg = 2.20462262 lb (the international pound is exactly 0.45359237 kg). */
    public static final BigDecimal LB_PER_KG = new BigDecimal("2.20462262");
    private static final String KEY = "weightUnit";
    private static WeightUnit current = load();

    private Units() {
    }

    public static WeightUnit current() {
        return current;
    }

    /** "kg" or "lb". */
    public static String label() {
        return current.label();
    }

    public static void set(WeightUnit unit) {
        current = unit;
        try {
            Preferences.userNodeForPackage(Units.class).put(KEY, unit.name());
        } catch (RuntimeException e) {
            // no preference storage on this computer: the choice still holds until the app closes
        }
    }

    /** A kg value in the given unit: kg keeps 2 decimals, lb gets 1 (135.0 lb, not 134.99 lb). */
    public static BigDecimal fromKg(BigDecimal kg, WeightUnit unit) {
        return unit == WeightUnit.KG ? kg.setScale(2, RoundingMode.HALF_UP)
                : kg.multiply(LB_PER_KG).setScale(1, RoundingMode.HALF_UP);
    }

    /** A value typed in the given unit, as kg with 2 decimals (what the database stores). */
    public static BigDecimal toKg(BigDecimal value, WeightUnit unit) {
        return unit == WeightUnit.KG ? value.setScale(2, RoundingMode.HALF_UP)
                : value.divide(LB_PER_KG, 2, RoundingMode.HALF_UP);
    }

    private static WeightUnit load() {
        try {
            return WeightUnit.valueOf(Preferences.userNodeForPackage(Units.class).get(KEY, WeightUnit.KG.name()));
        } catch (RuntimeException e) {
            return WeightUnit.KG;
        }
    }
}
