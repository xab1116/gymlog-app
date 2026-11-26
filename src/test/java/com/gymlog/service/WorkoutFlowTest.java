package com.gymlog.service;

import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.model.Exercise;
import com.gymlog.model.PersonalRecord;
import com.gymlog.model.ProgressPoint;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutExercise;
import com.gymlog.model.WorkoutStatus;
import com.gymlog.model.WorkoutSummary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Workouts made of exercise cards: routines, adding and removing exercises, duration, muscle split, records. */
class WorkoutFlowTest {
    private FakeExerciseDao exerciseDao;
    private FakeWorkoutDao workoutDao;
    private FakeRoutineDao routineDao;
    private WorkoutService workouts;
    private RoutineService routines;
    private Exercise bench;
    private Exercise curl;
    private Exercise squat;

    @BeforeEach
    void setUp() {
        exerciseDao = new FakeExerciseDao();
        workoutDao = new FakeWorkoutDao(exerciseDao);
        routineDao = new FakeRoutineDao();
        workouts = new WorkoutService(workoutDao, exerciseDao, routineDao);
        routines = new RoutineService(routineDao, exerciseDao);
        bench = add("Bench Press", FakeExerciseDao.CHEST, true);
        curl = add("Barbell Curl", FakeExerciseDao.BICEPS, true);
        squat = add("Barbell Squat", FakeExerciseDao.QUADS, true);
    }

    private Exercise add(String name, com.gymlog.model.Muscle muscle, boolean active) {
        return exerciseDao.findById(exerciseDao.insert(new Exercise(0, name, muscle, active)));
    }

    // ---------------------------------------------------------------- empty workout + exercise cards

    @Test
    @DisplayName("an empty workout records its start time and starts with no exercises")
    void emptyWorkoutHasAStartTime() throws Exception {
        Workout w = workouts.start();
        assertNotNull(w.getStartedAt());
        assertNull(w.getFinishedAt());
        assertEquals("Workout", w.getDisplayName());
        assertTrue(workouts.exercisesOf(w.getId()).isEmpty());
    }

    @Test
    void exercisesAreCardsInTheOrderTheyWereAdded() throws Exception {
        int id = workouts.start().getId();
        workouts.addExercise(id, squat);
        workouts.addExercise(id, bench);
        workouts.addSet(id, bench, "8", "60");
        List<WorkoutExercise> cards = workouts.exercisesOf(id);
        assertEquals(List.of("Barbell Squat", "Bench Press"), cards.stream().map(c -> c.exercise().getName()).toList());
        assertEquals(0, cards.get(0).sets().size());
        assertEquals(1, cards.get(1).sets().size());
    }

    @Test
    void anExerciseCanOnlyBeAddedOnce() throws Exception {
        int id = workouts.start().getId();
        workouts.addExercise(id, bench);
        assertThrows(DomainException.class, () -> workouts.addExercise(id, bench));
    }

    @Test
    @DisplayName("BR-04: an inactive exercise cannot be added")
    void inactiveExerciseCannotBeAdded() throws Exception {
        Exercise old = add("Old Move", FakeExerciseDao.TRICEPS, false);
        int id = workouts.start().getId();
        assertThrows(DomainException.class, () -> workouts.addExercise(id, old));
    }

    @Test
    @DisplayName("BR-09: at most 20 exercises per workout")
    void twentyOneExercisesAreRefused() throws Exception {
        int id = workouts.start().getId();
        for (int i = 0; i < WorkoutService.MAX_EXERCISES; i++) {
            workouts.addExercise(id, add("Move " + i, FakeExerciseDao.LATS, true));
        }
        Exercise extra = add("One Too Many", FakeExerciseDao.LATS, true);
        assertThrows(DomainException.class, () -> workouts.addExercise(id, extra));
    }

    @Test
    void removingAnExerciseRemovesItsSets() throws Exception {
        int id = workouts.start().getId();
        workouts.addSet(id, bench, "8", "60");
        workouts.addSet(id, curl, "10", "30");
        workouts.removeExercise(id, bench.getId());
        assertEquals(1, workouts.exercisesOf(id).size());
        assertEquals(1, workouts.findSets(id).size());
        assertThrows(NotFoundException.class, () -> workouts.removeExercise(id, bench.getId()));
    }

    @Test
    void lastTimeIsShownOnTheCard() throws Exception {
        int old = workoutDao.addWorkout(LocalDate.now().minusDays(3), WorkoutStatus.COMPLETED);
        workoutDao.insertSet(old, bench.getId(), 6, new BigDecimal("70.00"));
        int id = workouts.start().getId();
        workouts.addExercise(id, bench);
        assertEquals(6, workouts.exercisesOf(id).get(0).last().reps());
    }

    // ---------------------------------------------------------------- routines

    @Test
    @DisplayName("starting a routine creates its exercise cards with their targets")
    void routineStartsWithItsExercisesAndTargets() throws Exception {
        int routineId = routines.create("Push Day");
        routines.addExercise(routineId, bench, "4", "8");
        routines.addExercise(routineId, curl, "3", "12");

        Workout w = workouts.startRoutine(routineId);
        assertEquals("Push Day", w.getDisplayName());
        List<WorkoutExercise> cards = workouts.exercisesOf(w.getId());
        assertEquals(2, cards.size());
        assertEquals(4, cards.get(0).target().targetSets());
        assertEquals(12, cards.get(1).target().targetReps());
    }

    @Test
    void anEmptyRoutineCannotBeStarted() throws Exception {
        int routineId = routines.create("Nothing Yet");
        assertThrows(DomainException.class, () -> workouts.startRoutine(routineId));
        assertNull(workouts.current());
    }

    @Test
    @DisplayName("BR-05 also applies to routines: one workout at a time")
    void routineCannotStartWhileAWorkoutIsGoing() throws Exception {
        int routineId = routines.create("Legs");
        routines.addExercise(routineId, squat, "5", "5");
        workouts.start();
        assertThrows(DomainException.class, () -> workouts.startRoutine(routineId));
    }

    // ---------------------------------------------------------------- finish: duration and muscle split

    @Test
    void finishingRecordsTheEndTime() throws Exception {
        int id = workouts.start().getId();
        workouts.addSet(id, bench, "8", "60");
        workouts.finish(id);
        Workout done = workoutDao.findById(id);
        assertNotNull(done.getFinishedAt());
        assertTrue(!done.getFinishedAt().isBefore(done.getStartedAt()));
        assertNotNull(done.duration(LocalDateTime.now()));
    }

    @Test
    @DisplayName("the muscle split shares sets per muscle group, biggest first")
    void muscleSplitAfterFinishing() throws Exception {
        int id = workouts.start().getId();
        workouts.addSet(id, bench, "8", "60");
        workouts.addSet(id, bench, "8", "60");
        workouts.addSet(id, bench, "8", "60");
        workouts.addSet(id, curl, "10", "30");
        workouts.finish(id);

        WorkoutSummary s = workouts.summary(id);
        assertEquals(4, s.sets());
        assertEquals(new BigDecimal("1740.00"), s.volume());
        assertEquals("Chest", s.split().get(0).group());
        assertEquals(75, s.split().get(0).percent());
        assertEquals("Arms", s.split().get(1).group());
        assertEquals(25, s.split().get(1).percent());
    }

    // ---------------------------------------------------------------- records

    @Test
    @DisplayName("records: heaviest weight, estimated 1-rep max, most reps, best set volume")
    void personalRecords() throws Exception {
        int a = workoutDao.addWorkout(LocalDate.of(2026, 11, 1), WorkoutStatus.COMPLETED);
        workoutDao.insertSet(a, bench.getId(), 10, new BigDecimal("60.00"));    // 1RM 80.00, volume 600
        int b = workoutDao.addWorkout(LocalDate.of(2026, 11, 8), WorkoutStatus.COMPLETED);
        workoutDao.insertSet(b, bench.getId(), 3, new BigDecimal("75.00"));     // heaviest; 1RM 82.50
        int open = workouts.start().getId();
        workouts.addSet(open, bench, "1", "200");                              // in progress: not a record yet

        List<PersonalRecord> records = workouts.records();
        assertEquals(1, records.size());
        PersonalRecord r = records.get(0);
        assertEquals(new BigDecimal("75.00"), r.heaviest());
        assertEquals(LocalDate.of(2026, 11, 8), r.heaviestDate());
        assertEquals(new BigDecimal("82.50"), r.estimatedOneRepMax());
        assertEquals(10, r.mostReps());
        assertEquals(new BigDecimal("600.00"), r.bestSetVolume());
    }

    @Test
    @DisplayName("progress: one point per day, oldest first, best set and day volume")
    void progressPerDay() throws Exception {
        int later = workoutDao.addWorkout(LocalDate.of(2026, 11, 8), WorkoutStatus.COMPLETED);
        workoutDao.insertSet(later, bench.getId(), 5, new BigDecimal("80.00"));
        int earlier = workoutDao.addWorkout(LocalDate.of(2026, 11, 1), WorkoutStatus.COMPLETED);
        workoutDao.insertSet(earlier, bench.getId(), 10, new BigDecimal("60.00"));
        workoutDao.insertSet(earlier, bench.getId(), 8, new BigDecimal("65.00"));
        workoutDao.insertSet(earlier, curl.getId(), 10, new BigDecimal("30.00"));    // another exercise: ignored
        int open = workouts.start().getId();
        workouts.addSet(open, bench, "1", "150");                                   // not finished: ignored

        List<ProgressPoint> points = workouts.progress(bench.getId());
        assertEquals(2, points.size());
        assertEquals(LocalDate.of(2026, 11, 1), points.get(0).date());
        assertEquals(new BigDecimal("65.00"), points.get(0).heaviest());
        assertEquals(new BigDecimal("1120.00"), points.get(0).volume());            // 600 + 520
        assertEquals(new BigDecimal("82.33"), points.get(0).estimatedOneRepMax());  // 65 x (1 + 8/30)
        assertEquals(new BigDecimal("80.00"), points.get(1).heaviest());
        assertTrue(workouts.progress(squat.getId()).isEmpty());
    }

    @Test
    void oneRepIsItsOwnMax() {
        assertEquals(new BigDecimal("100.00"), WorkoutService.estimatedOneRepMax(new BigDecimal("100"), 1));
        assertEquals(new BigDecimal("133.33"), WorkoutService.estimatedOneRepMax(new BigDecimal("100"), 10));
    }
}
