package com.gymlog.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** BR-06 lives in the enum: only IN_PROGRESS can change, and only to COMPLETED. */
class WorkoutStatusTest {
    @Test
    void onlyInProgressIsEditable() {
        assertTrue(WorkoutStatus.IN_PROGRESS.isEditable());
        assertFalse(WorkoutStatus.COMPLETED.isEditable());
    }

    @Test
    void theOnlyMoveIsInProgressToCompleted() {
        assertTrue(WorkoutStatus.IN_PROGRESS.canTransitionTo(WorkoutStatus.COMPLETED));
        assertFalse(WorkoutStatus.COMPLETED.canTransitionTo(WorkoutStatus.IN_PROGRESS));
        assertFalse(WorkoutStatus.IN_PROGRESS.canTransitionTo(WorkoutStatus.IN_PROGRESS));
        assertFalse(WorkoutStatus.COMPLETED.canTransitionTo(WorkoutStatus.COMPLETED));
    }

    @Test
    void labelsAreReadable() {
        assertEquals("In progress", WorkoutStatus.IN_PROGRESS.label());
        assertEquals("Completed", WorkoutStatus.COMPLETED.label());
    }
}
