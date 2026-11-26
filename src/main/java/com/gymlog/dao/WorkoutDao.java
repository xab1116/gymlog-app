package com.gymlog.dao;

import com.gymlog.model.DashboardStats;
import com.gymlog.model.LastSet;
import com.gymlog.model.LoggedSet;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** What the service layer needs from the workout and workout_set tables. Implemented with JDBC. */
public interface WorkoutDao {
    /**
     * Starts a workout: IN_PROGRESS, dated startedAt's day. name and routineId are null for an empty workout.
     * @return the new workout id
     */
    int insert(LocalDateTime startedAt, String name, Integer routineId);

    /** One workout with its set count and volume, or null. */
    Workout findById(int id);

    /** The workout that is still IN_PROGRESS, or null if there is none. */
    Workout findInProgress();

    /** All workouts, newest first, with set count and volume. */
    List<Workout> findAll();

    /** Workouts dated from..to (both included), newest first, with set count and volume. */
    List<Workout> findByDate(LocalDate from, LocalDate to);

    /** The sets of one workout, in the order they were logged. */
    List<WorkoutSet> findSets(int workoutId);

    /** @return the new set id */
    int insertSet(int workoutId, int exerciseId, int reps, BigDecimal weightKg);

    /** Changes the reps and weight of one set. @return false if no set with that id belongs to that workout */
    boolean updateSet(int workoutId, int setId, int reps, BigDecimal weightKg);

    /** The newest set of one exercise from a COMPLETED workout, or null if there is none. */
    LastSet findLastCompletedSet(int exerciseId);

    /** @return false if no set with that id belongs to that workout */
    boolean deleteSet(int workoutId, int setId);

    /**
     * Marks an IN_PROGRESS workout COMPLETED and records when it ended.
     * @return false if no IN_PROGRESS workout has that id (not found, or already finished)
     */
    boolean finish(int id, LocalDateTime finishedAt);

    /** The exercises of a workout (its exercise cards), in order. */
    List<Integer> findExerciseIds(int workoutId);

    /** Adds an exercise card at the end. @return false if the exercise is already in the workout */
    boolean addExercise(int workoutId, int exerciseId);

    /** Removes an exercise card and its sets in one transaction. @return false if it was not in the workout */
    boolean removeExercise(int workoutId, int exerciseId);

    /** Deletes the workout, its exercises, and all its sets in one transaction. @return false if not found */
    boolean delete(int id);

    /** Sets of COMPLETED workouts dated from..to (both included). */
    List<WorkoutSet> findCompletedSets(LocalDate from, LocalDate to);

    /** Every set of every COMPLETED workout with the workout's date (for personal records). */
    List<LoggedSet> findCompletedLoggedSets();

    /** Dashboard cards: workouts, sets, reps, and total volume (reps x kg), counting COMPLETED workouts only. */
    DashboardStats findCompletedTotals();

    /**
     * Dashboard chart and calendar: how many COMPLETED workouts fall on each date from..to.
     * Dates with no workout are not in the map.
     */
    Map<LocalDate, Integer> countCompletedPerDay(LocalDate from, LocalDate to);
}
