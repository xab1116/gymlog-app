package com.gymlog.model;

import java.math.BigDecimal;

/** One set of a workout (table workout_set). */
public class WorkoutSet {
    private final Exercise exercise;
    private final int reps;
    private final BigDecimal weightKg;

    public WorkoutSet(Exercise exercise, int reps, BigDecimal weightKg) {
        this.exercise = exercise;
        this.reps = reps;
        this.weightKg = weightKg;
    }

    public Exercise getExercise() { return exercise; }
    public int getReps() { return reps; }
    public BigDecimal getWeightKg() { return weightKg; }

    /** Volume = reps x weight. A bodyweight set (0 kg) has 0 volume. */
    public BigDecimal volume() {
        return weightKg.multiply(BigDecimal.valueOf(reps));
    }
}
