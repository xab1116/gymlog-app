package com.gymlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The newest set of one exercise from a completed workout, for the "Last time" hint on the Workout screen.
 * A record: Java writes the constructor and the getters reps(), weightKg(), and date() for us.
 */
public record LastSet(int reps, BigDecimal weightKg, LocalDate date) {
}
