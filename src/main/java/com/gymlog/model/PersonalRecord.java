package com.gymlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * The best sets of one exercise.
 * estimatedOneRepMax uses the Epley formula: weight x (1 + reps / 30), the weight you could lift once.
 */
public record PersonalRecord(Exercise exercise, BigDecimal heaviest, LocalDate heaviestDate,
                             BigDecimal estimatedOneRepMax, int mostReps, BigDecimal bestSetVolume) {
}
