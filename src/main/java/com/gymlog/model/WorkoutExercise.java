package com.gymlog.model;

import java.util.List;

/**
 * One exercise card of a workout: the exercise, the sets logged for it so far, the routine's target (or null),
 * and the newest set of this exercise from an earlier completed workout (or null).
 */
public record WorkoutExercise(Exercise exercise, List<WorkoutSet> sets, RoutineItem target, LastSet last) {
}
