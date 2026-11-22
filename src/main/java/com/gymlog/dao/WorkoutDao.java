package com.gymlog.dao;

import com.gymlog.model.Workout;

import java.time.LocalDate;
import java.util.List;

/** What the service layer needs from the workout and workout_set tables. Implemented with JDBC. */
public interface WorkoutDao {
    /** Saves the workout and all its sets in one transaction. @return the new workout id */
    int insert(Workout workout);

    /** All workouts, newest first, with their total volume. Sets are not loaded. */
    List<Workout> findAll();

    /** COMPLETED workouts on that date, with their sets loaded. */
    List<Workout> findCompletedByDate(LocalDate date);
}
