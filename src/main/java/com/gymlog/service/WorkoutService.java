package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.dao.WorkoutDao;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;
import com.gymlog.report.ProgressReport;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/** Business rules for workouts: BR-02, BR-03, BR-04. */
public class WorkoutService {
    public static final int MAX_REPS = 50;
    private static final BigDecimal MAX_WEIGHT = new BigDecimal("500.00");

    private final WorkoutDao workoutDao;
    private final ExerciseDao exerciseDao;

    public WorkoutService(WorkoutDao workoutDao, ExerciseDao exerciseDao) {
        this.workoutDao = workoutDao;
        this.exerciseDao = exerciseDao;
    }

    /** BR-02: reps per set must be 1 to 50. */
    public void validateReps(int reps) throws ValidationException {
        if (reps < 1 || reps > MAX_REPS) {
            throw new ValidationException("Reps must be between 1 and " + MAX_REPS + ".");
        }
    }

    /** BR-03: weight must be 0 to 500 kg (0 means bodyweight). Returns it with 2 decimal places. */
    public BigDecimal parseWeight(String text) throws ValidationException {
        BigDecimal weight;
        try {
            weight = new BigDecimal(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Weight must be a number. Use 0 for bodyweight.");
        }
        weight = weight.setScale(2, RoundingMode.HALF_UP);
        if (weight.signum() < 0 || weight.compareTo(MAX_WEIGHT) > 0) {
            throw new ValidationException("Weight must be between 0 and 500 kg.");
        }
        return weight;
    }

    /**
     * Checks everything, reads the current exercises from the database, and saves the workout.
     * @return the new workout number
     */
    public int saveWorkout(List<WorkoutSet> requested) throws ValidationException, NotFoundException {
        if (requested == null || requested.isEmpty()) {         // BR-04
            throw new ValidationException("Add at least one set to the workout.");
        }

        Workout workout = new Workout(0, LocalDate.now(), WorkoutStatus.COMPLETED, BigDecimal.ZERO);
        for (WorkoutSet set : requested) {
            validateReps(set.getReps());
            Exercise current = exerciseDao.findById(set.getExercise().getId());
            if (current == null) {
                throw new NotFoundException("Exercise not found.");
            }
            workout.getSets().add(new WorkoutSet(current, set.getReps(), set.getWeightKg()));
        }
        workout.recalculateVolume();
        return workoutDao.insert(workout);
    }

    public List<Workout> findAll() {
        return workoutDao.findAll();
    }

    public ProgressReport progressReport(LocalDate date) {
        return new ProgressReport(date, workoutDao.findCompletedByDate(date));
    }
}
