package com.gymlog.dao;

import com.gymlog.model.DashboardStats;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** What the service layer needs from the workout and workout_set tables. Implemented with JDBC. */
public interface WorkoutDao {
    /** Creates an empty workout. @return the new workout id */
    int insert(LocalDate date, WorkoutStatus status);

    /** One workout with its set count and volume, or null. */
    Workout findById(int id);

    /** The workout that is still IN_PROGRESS, or null if there is none. */
    Workout findInProgress();

    /** All workouts, newest first, with set count and volume. */
    List<Workout> findAll();

    /** The sets of one workout, in the order they were logged. */
    List<WorkoutSet> findSets(int workoutId);

    /** @return the new set id */
    int insertSet(int workoutId, int exerciseId, int reps, BigDecimal weightKg);

    /** @return false if no set with that id belongs to that workout */
    boolean deleteSet(int workoutId, int setId);

    /**
     * Changes the status only if the workout still has the expected status.
     * @return false if no row matched (not found, or someone already changed it)
     */
    boolean updateStatus(int id, WorkoutStatus expected, WorkoutStatus target);

    /** Deletes the workout and all its sets in one transaction. @return false if not found */
    boolean delete(int id);

    /** Sets of COMPLETED workouts dated from..to (both included). */
    List<WorkoutSet> findCompletedSets(LocalDate from, LocalDate to);

    /** Dashboard cards: workouts, sets, reps, and kg lifted, counting COMPLETED workouts only. */
    DashboardStats findCompletedTotals();

    /**
     * Dashboard chart and calendar: how many COMPLETED workouts fall on each date from..to.
     * Dates with no workout are not in the map.
     */
    Map<LocalDate, Integer> countCompletedPerDay(LocalDate from, LocalDate to);
}
