package com.gymlog.model;

import java.math.BigDecimal;

/** One logged set of a workout (table workout_set). */
public class WorkoutSet {
    private final int id;
    private final int workoutId;
    private final Exercise exercise;
    private final int reps;
    private final BigDecimal weightKg;

    public WorkoutSet(int id, int workoutId, Exercise exercise, int reps, BigDecimal weightKg) {
        this.id = id;
        this.workoutId = workoutId;
        this.exercise = exercise;
        this.reps = reps;
        this.weightKg = weightKg;
    }

    public int getId() { return id; }
    public int getWorkoutId() { return workoutId; }
    public Exercise getExercise() { return exercise; }
    public int getReps() { return reps; }
    public BigDecimal getWeightKg() { return weightKg; }

    /** Volume = reps x weight. A bodyweight set (0 kg) has 0 volume. */
    public BigDecimal volume() {
        return weightKg.multiply(BigDecimal.valueOf(reps));
    }
}
