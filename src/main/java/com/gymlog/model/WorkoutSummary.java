package com.gymlog.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/** What a finished workout looked like: totals, duration (may be null), and how the sets split over muscle groups. */
public record WorkoutSummary(Workout workout, int sets, BigDecimal volume, Duration duration, List<MuscleShare> split) {

    /** One muscle group's share of the workout, by number of sets. */
    public record MuscleShare(String group, int sets, BigDecimal volume, int percent) {
    }
}
