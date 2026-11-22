package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.dao.WorkoutDao;
import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.DashboardStats;
import com.gymlog.model.Exercise;
import com.gymlog.model.LastSet;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;
import com.gymlog.report.ProgressReport;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

/** Business rules for workouts and sets: BR-02, BR-03, BR-04, BR-05, BR-06, BR-08. */
public class WorkoutService {
    public static final int MIN_REPS = 1;
    public static final int MAX_REPS = 50;
    public static final BigDecimal MAX_WEIGHT = new BigDecimal("500.00");
    public static final int MAX_SETS = 40;

    private final WorkoutDao workoutDao;
    private final ExerciseDao exerciseDao;

    public WorkoutService(WorkoutDao workoutDao, ExerciseDao exerciseDao) {
        this.workoutDao = workoutDao;
        this.exerciseDao = exerciseDao;
    }

    /** The workout that is still going, or null. */
    public Workout current() {
        return workoutDao.findInProgress();
    }

    /** BR-05: only one workout can be IN_PROGRESS at a time. */
    public Workout start() throws DomainException, NotFoundException {
        if (workoutDao.findInProgress() != null) {
            throw new DomainException("Finish or discard the current workout first.");
        }
        int id = workoutDao.insert(LocalDate.now(), WorkoutStatus.IN_PROGRESS);
        return find(id);
    }

    /** Checks every rule, then saves one set to the workout right away. */
    public void addSet(int workoutId, Exercise selected, String repsText, String weightText)
            throws ValidationException, DomainException, NotFoundException {
        if (selected == null) {
            throw new ValidationException("Choose an exercise.");
        }
        int reps = parseReps(repsText);                        // BR-02
        BigDecimal weight = parseWeight(weightText);           // BR-03

        Workout workout = find(workoutId);
        requireEditable(workout);                              // BR-06
        if (workout.getSetCount() >= MAX_SETS) {               // BR-08
            throw new DomainException("A workout can have at most " + MAX_SETS + " sets.");
        }
        Exercise current = exerciseDao.findById(selected.getId());
        if (current == null) {
            throw new NotFoundException("Exercise not found.");
        }
        if (!current.isActive()) {                             // BR-04
            throw new DomainException("This exercise is inactive. Choose another one.");
        }
        workoutDao.insertSet(workoutId, current.getId(), reps, weight);
    }

    /** Changes the reps and weight of one set. The same rules as adding a set apply. */
    public void editSet(int workoutId, int setId, String repsText, String weightText)
            throws ValidationException, DomainException, NotFoundException {
        int reps = parseReps(repsText);                        // BR-02
        BigDecimal weight = parseWeight(weightText);           // BR-03
        requireEditable(find(workoutId));                      // BR-06
        if (!workoutDao.updateSet(workoutId, setId, reps, weight)) {
            throw new NotFoundException("Set not found. It may have been removed.");
        }
    }

    /** The newest set of this exercise from a completed workout, or null if it was never done. */
    public LastSet lastTime(int exerciseId) {
        return workoutDao.findLastCompletedSet(exerciseId);
    }

    public void removeSet(int workoutId, int setId) throws DomainException, NotFoundException {
        requireEditable(find(workoutId));                      // BR-06
        if (!workoutDao.deleteSet(workoutId, setId)) {
            throw new NotFoundException("Set not found.");
        }
    }

    /** BR-06: IN_PROGRESS to COMPLETED is the only status change, and it needs at least one set. */
    public void finish(int workoutId) throws DomainException, NotFoundException {
        Workout workout = find(workoutId);
        if (!workout.getStatus().canTransitionTo(WorkoutStatus.COMPLETED)) {
            throw new DomainException("This workout is already completed.");
        }
        if (workout.getSetCount() == 0) {
            throw new DomainException("Add at least one set before finishing, or discard the workout.");
        }
        if (!workoutDao.updateStatus(workoutId, WorkoutStatus.IN_PROGRESS, WorkoutStatus.COMPLETED)) {
            throw new DomainException("This workout is already completed.");
        }
    }

    /** Deletes an unfinished workout and its sets. Completed workouts are kept as history. */
    public void discard(int workoutId) throws DomainException, NotFoundException {
        requireEditable(find(workoutId));
        if (!workoutDao.delete(workoutId)) {
            throw new NotFoundException("Workout not found.");
        }
    }

    public List<Workout> findAll() {
        return workoutDao.findAll();
    }

    /**
     * History list. statusFilter null means all statuses.
     * Dates are typed as yyyy-MM-dd: both empty means no date filter, otherwise both are needed.
     */
    public List<Workout> findAll(WorkoutStatus statusFilter, String fromText, String toText)
            throws ValidationException {
        boolean noFrom = clean(fromText).isEmpty();
        boolean noTo = clean(toText).isEmpty();
        List<Workout> workouts;
        if (noFrom && noTo) {
            workouts = workoutDao.findAll();                   // no date filter
        } else if (noFrom || noTo) {
            throw new ValidationException("Enter both a From and a To date, or leave both empty.");
        } else {
            LocalDate from = parseDate(fromText, "From");
            LocalDate to = parseDate(toText, "To");
            if (from.isAfter(to)) {
                throw new ValidationException("The From date must be on or before the To date.");
            }
            workouts = workoutDao.findByDate(from, to);        // the date filter runs in SQL
        }
        if (statusFilter == null) {
            return workouts;
        }
        return workouts.stream().filter(w -> w.getStatus() == statusFilter).toList();   // status filter in Java
    }

    public List<WorkoutSet> findSets(int workoutId) {
        return workoutDao.findSets(workoutId);
    }

    /** Report for COMPLETED workouts between two dates typed as yyyy-MM-dd. */
    public ProgressReport report(String fromText, String toText) throws ValidationException {
        LocalDate from = parseDate(fromText, "From");
        LocalDate to = parseDate(toText, "To");
        if (from.isAfter(to)) {
            throw new ValidationException("The From date must be on or before the To date.");
        }
        return new ProgressReport(from, to, workoutDao.findCompletedSets(from, to));
    }

    /** Totals for the four dashboard cards (completed workouts only). */
    public DashboardStats dashboardStats() {
        return workoutDao.findCompletedTotals();
    }

    /** Completed workouts on each day of the current week. Index 0 = Monday ... 6 = Sunday. */
    public int[] completedPerDayThisWeek() {
        LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Map<LocalDate, Integer> perDay = workoutDao.countCompletedPerDay(monday, monday.plusDays(6));
        int[] counts = new int[7];
        for (int i = 0; i < 7; i++) {
            counts[i] = perDay.getOrDefault(monday.plusDays(i), 0);   // 0 when no workout that day
        }
        return counts;
    }

    /** Completed workouts per date for the whole year (for the calendar). */
    public Map<LocalDate, Integer> completedPerDayInYear(int year) {
        return workoutDao.countCompletedPerDay(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
    }

    /** BR-02: reps must be a whole number from 1 to 50. */
    public static int parseReps(String text) throws ValidationException {
        int reps;
        try {
            reps = Integer.parseInt(clean(text));
        } catch (NumberFormatException e) {
            throw new ValidationException("Reps must be a whole number.");
        }
        if (reps < MIN_REPS || reps > MAX_REPS) {
            throw new ValidationException("Reps must be between " + MIN_REPS + " and " + MAX_REPS + ".");
        }
        return reps;
    }

    /** BR-03: weight must be 0 to 500 kg (0 means bodyweight), kept to 2 decimal places. */
    public static BigDecimal parseWeight(String text) throws ValidationException {
        BigDecimal weight;
        try {
            weight = new BigDecimal(clean(text));
        } catch (NumberFormatException e) {
            throw new ValidationException("Weight must be a number. Use 0 for bodyweight.");
        }
        weight = weight.setScale(2, RoundingMode.HALF_UP);
        if (weight.signum() < 0 || weight.compareTo(MAX_WEIGHT) > 0) {
            throw new ValidationException("Weight must be between 0 and " + MAX_WEIGHT.toPlainString() + " kg.");
        }
        return weight;
    }

    private static LocalDate parseDate(String text, String label) throws ValidationException {
        try {
            return LocalDate.parse(clean(text));
        } catch (DateTimeParseException e) {
            throw new ValidationException(label + " date must use the format yyyy-MM-dd.");
        }
    }

    private static void requireEditable(Workout workout) throws DomainException {
        if (!workout.getStatus().isEditable()) {
            throw new DomainException("This workout is already completed and can no longer be changed.");
        }
    }

    private Workout find(int workoutId) throws NotFoundException {
        Workout workout = workoutDao.findById(workoutId);
        if (workout == null) {
            throw new NotFoundException("Workout not found.");
        }
        return workout;
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }
}
