package com.gymlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A set from a completed workout, with the workout's date (used to find personal records). */
public record LoggedSet(Exercise exercise, int reps, BigDecimal weightKg, LocalDate date) {
    public BigDecimal volume() {
        return weightKg.multiply(BigDecimal.valueOf(reps));
    }
}
