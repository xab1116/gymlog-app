package com.gymlog.model;

/** The life cycle of a workout. Rule BR-06 lives here, in one place. */
public enum WorkoutStatus {
    IN_PROGRESS, COMPLETED;

    /** Sets can only be added or removed while the workout is still going. */
    public boolean isEditable() {
        return this == IN_PROGRESS;
    }

    /** The only allowed move is IN_PROGRESS to COMPLETED. COMPLETED is final. */
    public boolean canTransitionTo(WorkoutStatus target) {
        return this == IN_PROGRESS && target == COMPLETED;
    }

    /** Shown in the tables: "In progress" instead of "IN_PROGRESS". */
    public String label() {
        return this == IN_PROGRESS ? "In progress" : "Completed";
    }
}
