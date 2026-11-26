package com.gymlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One day of one exercise: its heaviest set, best estimated one-rep max, and total volume that day (all in kg). */
public record ProgressPoint(LocalDate date, BigDecimal heaviest, BigDecimal estimatedOneRepMax, BigDecimal volume) {
}
