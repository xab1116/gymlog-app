package com.gymlog.model;

/** One exercise of a routine and how much of it to do: targetSets sets of targetReps reps. */
public record RoutineItem(Exercise exercise, int targetSets, int targetReps) {
}
