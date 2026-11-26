package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.dao.RoutineDao;
import com.gymlog.dao.WorkoutDao;
import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.DashboardStats;
import com.gymlog.model.Exercise;
import com.gymlog.model.LastSet;
import com.gymlog.model.LoggedSet;
import com.gymlog.model.PersonalRecord;
import com.gymlog.model.ProgressPoint;
import com.gymlog.model.Routine;
import com.gymlog.model.RoutineItem;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutExercise;
import com.gymlog.model.WorkoutStatus;
import com.gymlog.model.WorkoutSummary;
import com.gymlog.report.ProgressReport;
import com.gymlog.util.Units;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Business rules for workouts, their exercises, and sets: BR-02 to BR-06, BR-08, BR-09. */
public class WorkoutService {
    public static final int MIN_REPS = 1;
    public static final int MAX_REPS = 50;
    public static final BigDecimal MAX_WEIGHT = new BigDecimal("500.00");
    public static final int MAX_SETS = 40;
    public static final int MAX_EXERCISES = 20;

    private final WorkoutDao workoutDao;
    private final ExerciseDao exerciseDao;
    private final RoutineDao routineDao;

    public WorkoutService(WorkoutDao workoutDao, ExerciseDao exerciseDao, RoutineDao routineDao) {
        this.workoutDao = workoutDao;
        this.exerciseDao = exerciseDao;
        this.routineDao = routineDao;
    }

    /** The workout that is still going, or null. */
    public Workout current() {
        return workoutDao.findInProgress();
    }

    /** Starts an empty workout; exercises are added one by one. BR-05: only one workout can be IN_PROGRESS. */
    public Workout start() throws DomainException, NotFoundException {
        return begin(null, null);
    }

    /** Starts a workout from a routine: its name and its (active) exercises, in order, ready for their sets. */
    public Workout startRoutine(int routineId) throws DomainException, NotFoundException {
        Routine routine = routineDao.findById(routineId);
        if (routine == null) {
            throw new NotFoundException("Routine not found.");
        }
        if (routine.items().isEmpty()) {
            throw new DomainException("This routine has no exercises yet. Add some on the Routines screen first.");
        }
        Workout workout = begin(routine.name(), routine.id());
        for (RoutineItem item : routine.items()) {
            if (item.exercise().isActive()) {                  // BR-04: inactive exercises are skipped
                workoutDao.addExercise(workout.getId(), item.exercise().getId());
            }
        }
        return workout;
    }

    private Workout begin(String name, Integer routineId) throws DomainException, NotFoundException {
        if (workoutDao.findInProgress() != null) {             // BR-05
            throw new DomainException("Finish or discard the current workout first.");
        }
        int id = workoutDao.insert(LocalDateTime.now().withNano(0), name, routineId);
        return find(id);
    }

    /** Adds an exercise card to the workout (BR-04 active, BR-06 editable, BR-09 at most 20, no duplicates). */
    public void addExercise(int workoutId, Exercise selected) throws ValidationException, DomainException, NotFoundException {
        if (selected == null) {
            throw new ValidationException("Choose an exercise.");
        }
        requireEditable(find(workoutId));                      // BR-06
        Exercise current = exerciseDao.findById(selected.getId());
        if (current == null) {
            throw new NotFoundException("Exercise not found.");
        }
        if (!current.isActive()) {                             // BR-04
            throw new DomainException("This exercise is inactive. Choose another one.");
        }
        List<Integer> ids = workoutDao.findExerciseIds(workoutId);
        if (ids.contains(current.getId())) {
            throw new DomainException(current.getName() + " is already in this workout.");
        }
        if (ids.size() >= MAX_EXERCISES) {                     // BR-09
            throw new DomainException("A workout can have at most " + MAX_EXERCISES + " exercises.");
        }
        workoutDao.addExercise(workoutId, current.getId());
    }

    /** Removes an exercise card and its sets from an unfinished workout. */
    public void removeExercise(int workoutId, int exerciseId) throws DomainException, NotFoundException {
        requireEditable(find(workoutId));                      // BR-06
        if (!workoutDao.removeExercise(workoutId, exerciseId)) {
            throw new NotFoundException("This exercise is not in the workout.");
        }
    }

    /** The exercise cards of a workout: each exercise with its sets, its routine target, and its last time. */
    public List<WorkoutExercise> exercisesOf(int workoutId) throws NotFoundException {
        Workout workout = find(workoutId);
        Map<Integer, RoutineItem> targets = new HashMap<>();
        if (workout.getRoutineId() != null) {
            Routine routine = routineDao.findById(workout.getRoutineId());
            if (routine != null) {
                routine.items().forEach(item -> targets.put(item.exercise().getId(), item));
            }
        }
        List<WorkoutSet> sets = workoutDao.findSets(workoutId);
        List<WorkoutExercise> cards = new ArrayList<>();
        for (int exerciseId : workoutDao.findExerciseIds(workoutId)) {
            Exercise exercise = exerciseDao.findById(exerciseId);
            if (exercise == null) {
                continue;
            }
            List<WorkoutSet> own = sets.stream().filter(set -> set.getExercise().getId() == exerciseId).toList();
            cards.add(new WorkoutExercise(exercise, own, targets.get(exerciseId),
                    workoutDao.findLastCompletedSet(exerciseId)));
        }
        return cards;
    }

    /** Checks every rule, then saves one set to the workout right away. */
    public void addSet(int workoutId, Exercise selected, String repsText, String weightText)
            throws ValidationException, DomainException, NotFoundException {
        addSet(workoutId, selected, repsText, weightText, Units.WeightUnit.KG);
    }

    /** weightText is in the given unit; it is stored in kg. */
    public void addSet(int workoutId, Exercise selected, String repsText, String weightText, Units.WeightUnit unit)
            throws ValidationException, DomainException, NotFoundException {
        if (selected == null) {
            throw new ValidationException("Choose an exercise.");
        }
        int reps = parseReps(repsText);                        // BR-02
        BigDecimal weight = parseWeight(weightText, unit);     // BR-03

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
        workoutDao.addExercise(workoutId, current.getId());   // its card, if it was not there yet
    }

    /** Changes the reps and weight of one set. The same rules as adding a set apply. */
    public void editSet(int workoutId, int setId, String repsText, String weightText)
            throws ValidationException, DomainException, NotFoundException {
        editSet(workoutId, setId, repsText, weightText, Units.WeightUnit.KG);
    }

    /** weightText is in the given unit; it is stored in kg. */
    public void editSet(int workoutId, int setId, String repsText, String weightText, Units.WeightUnit unit)
            throws ValidationException, DomainException, NotFoundException {
        int reps = parseReps(repsText);                        // BR-02
        BigDecimal weight = parseWeight(weightText, unit);     // BR-03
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
        if (!workoutDao.finish(workoutId, LocalDateTime.now().withNano(0))) {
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

    /** Totals, duration, and the muscle split (share of sets per muscle group) of one workout. */
    public WorkoutSummary summary(int workoutId) throws NotFoundException {
        Workout workout = find(workoutId);
        List<WorkoutSet> sets = workoutDao.findSets(workoutId);
        Map<String, Integer> setsPerGroup = new LinkedHashMap<>();
        Map<String, BigDecimal> volumePerGroup = new HashMap<>();
        BigDecimal volume = BigDecimal.ZERO;
        for (WorkoutSet set : sets) {
            String group = set.getExercise().getMuscleGroup();
            setsPerGroup.merge(group, 1, Integer::sum);
            volumePerGroup.merge(group, set.volume(), BigDecimal::add);
            volume = volume.add(set.volume());
        }
        List<WorkoutSummary.MuscleShare> split = new ArrayList<>();
        for (Map.Entry<String, Integer> e : setsPerGroup.entrySet()) {
            int percent = Math.round(e.getValue() * 100f / sets.size());
            split.add(new WorkoutSummary.MuscleShare(e.getKey(), e.getValue(), volumePerGroup.get(e.getKey()), percent));
        }
        split.sort(Comparator.comparingInt(WorkoutSummary.MuscleShare::sets).reversed());   // biggest share first
        return new WorkoutSummary(workout, sets.size(), volume, workout.duration(LocalDateTime.now()), split);
    }

    /** The newest completed workout, or null if there is none yet. */
    public Workout lastCompleted() {
        return workoutDao.findAll().stream()
                .filter(w -> w.getStatus() == WorkoutStatus.COMPLETED).findFirst().orElse(null);
    }

    /**
     * Personal records per exercise from completed workouts: heaviest weight (and when), best estimated
     * one-rep max (Epley: weight x (1 + reps / 30); a single rep counts as itself), most reps, best set volume.
     */
    public List<PersonalRecord> records() {
        Map<Integer, PersonalRecord> best = new HashMap<>();
        for (LoggedSet set : workoutDao.findCompletedLoggedSets()) {
            BigDecimal oneRepMax = estimatedOneRepMax(set.weightKg(), set.reps());
            PersonalRecord old = best.get(set.exercise().getId());
            if (old == null) {
                best.put(set.exercise().getId(), new PersonalRecord(set.exercise(), set.weightKg(), set.date(),
                        oneRepMax, set.reps(), set.volume()));
                continue;
            }
            boolean heavier = set.weightKg().compareTo(old.heaviest()) > 0;   // ties keep the first (older) date
            best.put(set.exercise().getId(), new PersonalRecord(set.exercise(),
                    heavier ? set.weightKg() : old.heaviest(), heavier ? set.date() : old.heaviestDate(),
                    oneRepMax.max(old.estimatedOneRepMax()), Math.max(set.reps(), old.mostReps()),
                    set.volume().max(old.bestSetVolume())));
        }
        List<PersonalRecord> records = new ArrayList<>(best.values());
        records.sort(Comparator.comparing(r -> r.exercise().getName().toLowerCase()));
        return records;
    }

    /** How one exercise went over time: one point per day it was done in a completed workout, oldest first. */
    public List<ProgressPoint> progress(int exerciseId) {
        Map<LocalDate, ProgressPoint> byDate = new TreeMap<>();     // sorted by date
        for (LoggedSet set : workoutDao.findCompletedLoggedSets()) {
            if (set.exercise().getId() != exerciseId) {
                continue;
            }
            BigDecimal oneRepMax = estimatedOneRepMax(set.weightKg(), set.reps());
            ProgressPoint old = byDate.get(set.date());
            byDate.put(set.date(), old == null
                    ? new ProgressPoint(set.date(), set.weightKg(), oneRepMax, set.volume())
                    : new ProgressPoint(set.date(), set.weightKg().max(old.heaviest()),
                            oneRepMax.max(old.estimatedOneRepMax()), set.volume().add(old.volume())));
        }
        return new ArrayList<>(byDate.values());
    }

    public static BigDecimal estimatedOneRepMax(BigDecimal weight, int reps) {
        if (reps <= 1) {
            return weight.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal factor = BigDecimal.ONE.add(BigDecimal.valueOf(reps).divide(BigDecimal.valueOf(30), 6, RoundingMode.HALF_UP));
        return weight.multiply(factor).setScale(2, RoundingMode.HALF_UP);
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
        return parseWeight(text, Units.WeightUnit.KG);
    }

    /**
     * BR-03 for a weight typed in kg or lb: converted to kg first, then the same 0 to 500 kg limit applies
     * (0 to 1,102.3 lb), and the message names the unit the user typed in.
     */
    public static BigDecimal parseWeight(String text, Units.WeightUnit unit) throws ValidationException {
        BigDecimal weight;
        try {
            weight = new BigDecimal(clean(text));
        } catch (NumberFormatException e) {
            throw new ValidationException("Weight must be a number. Use 0 for bodyweight.");
        }
        BigDecimal kg = Units.toKg(weight, unit);
        if (kg.signum() < 0 || kg.compareTo(MAX_WEIGHT) > 0) {
            String max = unit == Units.WeightUnit.KG ? MAX_WEIGHT.toPlainString()
                    : String.format("%,.1f", Units.fromKg(MAX_WEIGHT, unit));
            throw new ValidationException("Weight must be between 0 and " + max + " " + unit.label() + ".");
        }
        return kg;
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
