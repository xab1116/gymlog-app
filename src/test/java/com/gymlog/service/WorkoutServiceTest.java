package com.gymlog.service;

import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import com.gymlog.model.LastSet;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;
import com.gymlog.util.Units;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Business rules BR-02 to BR-06 and BR-08, tested against in-memory DAOs (no database needed). */
class WorkoutServiceTest {
    private FakeExerciseDao exerciseDao;
    private FakeWorkoutDao workoutDao;
    private FakeRoutineDao routineDao;
    private WorkoutService service;
    private Exercise bench;

    @BeforeEach
    void setUp() {
        exerciseDao = new FakeExerciseDao();
        workoutDao = new FakeWorkoutDao(exerciseDao);
        routineDao = new FakeRoutineDao();
        service = new WorkoutService(workoutDao, exerciseDao, routineDao);
        bench = exerciseDao.findById(exerciseDao.insert(new Exercise(0, "Bench Press", FakeExerciseDao.CHEST, true)));
    }

    // ---------------------------------------------------------------- BR-05 one workout at a time

    @Test
    @DisplayName("start() saves an IN_PROGRESS workout dated today")
    void startCreatesWorkout() throws Exception {
        Workout w = service.start();
        assertEquals(WorkoutStatus.IN_PROGRESS, w.getStatus());
        assertEquals(LocalDate.now(), w.getDate());
        assertEquals(w.getId(), service.current().getId());
    }

    @Test
    @DisplayName("BR-05: a second workout cannot start while one is in progress")
    void secondStartIsRefused() throws Exception {
        service.start();
        DomainException e = assertThrows(DomainException.class, () -> service.start());
        assertEquals("Finish or discard the current workout first.", e.getMessage());
    }

    // ---------------------------------------------------------------- adding sets

    @Test
    void addSetSavesTheSet() throws Exception {
        int id = service.start().getId();
        service.addSet(id, bench, "10", "60");
        List<WorkoutSet> sets = service.findSets(id);
        assertEquals(1, sets.size());
        assertEquals(10, sets.get(0).getReps());
        assertEquals(new BigDecimal("60.00"), sets.get(0).getWeightKg());
    }

    @Test
    void addSetNeedsAnExercise() throws Exception {
        int id = service.start().getId();
        assertThrows(ValidationException.class, () -> service.addSet(id, null, "10", "60"));
    }

    @ParameterizedTest(name = "BR-02: reps \"{0}\" is refused")
    @ValueSource(strings = {"0", "51", "-3", "abc", "", "10.5"})
    void badRepsAreRefused(String reps) throws Exception {
        int id = service.start().getId();
        assertThrows(ValidationException.class, () -> service.addSet(id, bench, reps, "60"));
    }

    @ParameterizedTest(name = "BR-03: weight \"{0}\" is refused")
    @ValueSource(strings = {"-1", "500.01", "abc", ""})
    void badWeightsAreRefused(String weight) throws Exception {
        int id = service.start().getId();
        assertThrows(ValidationException.class, () -> service.addSet(id, bench, "10", weight));
    }

    @ParameterizedTest(name = "limits are allowed: reps {0}, weight {1}")
    @ValueSource(strings = {"1;0", "50;500", "12;62.5"})
    void limitsAreAllowed(String pair) throws Exception {
        String[] p = pair.split(";");
        int id = service.start().getId();
        service.addSet(id, bench, p[0], p[1]);
        assertEquals(1, service.findSets(id).size());
    }

    @Test
    void weightIsRoundedToTwoDecimals() throws Exception {
        assertEquals(new BigDecimal("62.56"), WorkoutService.parseWeight(" 62.555 "));
    }

    @Test
    @DisplayName("a weight typed in lb is stored in kg")
    void poundsAreStoredAsKilograms() throws Exception {
        int id = service.start().getId();
        service.addSet(id, bench, "10", "135", Units.WeightUnit.LB);
        assertEquals(new BigDecimal("61.23"), service.findSets(id).get(0).getWeightKg());
        assertEquals(new BigDecimal("135.0"), Units.fromKg(new BigDecimal("61.23"), Units.WeightUnit.LB));
    }

    @Test
    @DisplayName("BR-03 in lb: 0 to 1,102.3 lb, with the message in lb")
    void poundLimit() throws Exception {
        int id = service.start().getId();
        service.addSet(id, bench, "1", "1102.3", Units.WeightUnit.LB);
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.addSet(id, bench, "1", "1102.4", Units.WeightUnit.LB));
        assertEquals("Weight must be between 0 and 1,102.3 lb.", e.getMessage());
    }

    @Test
    void unitConversionBothWays() {
        assertEquals(new BigDecimal("100.00"), Units.fromKg(new BigDecimal("100"), Units.WeightUnit.KG));
        assertEquals(new BigDecimal("220.5"), Units.fromKg(new BigDecimal("100"), Units.WeightUnit.LB));
        assertEquals(new BigDecimal("45.36"), Units.toKg(new BigDecimal("100"), Units.WeightUnit.LB));
    }

    @Test
    @DisplayName("BR-04: an inactive exercise cannot be logged")
    void inactiveExerciseIsRefused() throws Exception {
        Exercise old = exerciseDao.findById(exerciseDao.insert(new Exercise(0, "Old Move", FakeExerciseDao.BICEPS, false)));
        int id = service.start().getId();
        assertThrows(DomainException.class, () -> service.addSet(id, old, "10", "20"));
    }

    @Test
    @DisplayName("BR-08: the 41st set is refused")
    void fortyOneSetsAreRefused() throws Exception {
        int id = service.start().getId();
        for (int i = 0; i < WorkoutService.MAX_SETS; i++) {
            service.addSet(id, bench, "5", "50");
        }
        DomainException e = assertThrows(DomainException.class, () -> service.addSet(id, bench, "5", "50"));
        assertEquals("A workout can have at most 40 sets.", e.getMessage());
    }

    // ---------------------------------------------------------------- editing and removing

    @Test
    void editSetChangesRepsAndWeight() throws Exception {
        int id = service.start().getId();
        service.addSet(id, bench, "8", "60");
        int setId = service.findSets(id).get(0).getId();
        service.editSet(id, setId, "12", "62.5");
        WorkoutSet s = service.findSets(id).get(0);
        assertEquals(12, s.getReps());
        assertEquals(new BigDecimal("62.50"), s.getWeightKg());
    }

    @Test
    void editingAMissingSetSaysNotFound() throws Exception {
        int id = service.start().getId();
        assertThrows(NotFoundException.class, () -> service.editSet(id, 999, "10", "60"));
    }

    @Test
    void removingTheSameSetTwiceSaysNotFound() throws Exception {
        int id = service.start().getId();
        service.addSet(id, bench, "8", "60");
        int setId = service.findSets(id).get(0).getId();
        service.removeSet(id, setId);
        assertThrows(NotFoundException.class, () -> service.removeSet(id, setId));
    }

    // ---------------------------------------------------------------- BR-06 finishing

    @Test
    void anEmptyWorkoutCannotBeFinished() throws Exception {
        int id = service.start().getId();
        assertThrows(DomainException.class, () -> service.finish(id));
    }

    @Test
    @DisplayName("BR-06: a finished workout can no longer be changed")
    void finishedWorkoutIsLocked() throws Exception {
        int id = service.start().getId();
        service.addSet(id, bench, "8", "60");
        int setId = service.findSets(id).get(0).getId();
        service.finish(id);

        assertEquals(WorkoutStatus.COMPLETED, workoutDao.findById(id).getStatus());
        assertNull(service.current());
        assertThrows(DomainException.class, () -> service.finish(id));
        assertThrows(DomainException.class, () -> service.addSet(id, bench, "8", "60"));
        assertThrows(DomainException.class, () -> service.editSet(id, setId, "9", "60"));
        assertThrows(DomainException.class, () -> service.removeSet(id, setId));
        assertThrows(DomainException.class, () -> service.discard(id));
    }

    @Test
    void discardDeletesTheWorkoutAndItsSets() throws Exception {
        int id = service.start().getId();
        service.addSet(id, bench, "8", "60");
        service.discard(id);
        assertNull(service.current());
        assertTrue(service.findSets(id).isEmpty());
    }

    // ---------------------------------------------------------------- history filter

    @Test
    void historyFilterNeedsBothDatesOrNone() {
        assertThrows(ValidationException.class, () -> service.findAll(null, "2026-11-01", ""));
        assertThrows(ValidationException.class, () -> service.findAll(null, "", "2026-11-30"));
    }

    @Test
    void historyFilterRefusesBadDates() {
        assertThrows(ValidationException.class, () -> service.findAll(null, "22/11/2026", "2026-11-30"));
        assertThrows(ValidationException.class, () -> service.findAll(null, "2026-02-30", "2026-03-01"));
        assertThrows(ValidationException.class, () -> service.findAll(null, "2026-11-30", "2026-11-01"));
    }

    @Test
    void historyFilterKeepsOnlyTheDateRangeAndStatus() throws Exception {
        workoutDao.addWorkout(LocalDate.of(2026, 1, 10), WorkoutStatus.COMPLETED);
        workoutDao.addWorkout(LocalDate.of(2026, 2, 10), WorkoutStatus.COMPLETED);
        workoutDao.addWorkout(LocalDate.of(2026, 2, 20), WorkoutStatus.IN_PROGRESS);

        assertEquals(3, service.findAll(null, "", "").size());
        assertEquals(2, service.findAll(null, "2026-02-01", "2026-02-28").size());
        assertEquals(1, service.findAll(WorkoutStatus.COMPLETED, "2026-02-01", "2026-02-28").size());
        assertEquals(0, service.findAll(null, "2020-01-01", "2020-12-31").size());
    }

    // ---------------------------------------------------------------- last time hint, dashboard

    @Test
    void lastTimeShowsTheNewestCompletedSetOnly() throws Exception {
        int older = workoutDao.addWorkout(LocalDate.now().minusDays(7), WorkoutStatus.COMPLETED);
        workoutDao.insertSet(older, bench.getId(), 10, new BigDecimal("50.00"));
        int newer = workoutDao.addWorkout(LocalDate.now().minusDays(1), WorkoutStatus.COMPLETED);
        workoutDao.insertSet(newer, bench.getId(), 8, new BigDecimal("60.00"));
        int open = service.start().getId();                       // in progress: must be ignored
        service.addSet(open, bench, "5", "100");

        LastSet last = service.lastTime(bench.getId());
        assertNotNull(last);
        assertEquals(8, last.reps());
        assertEquals(new BigDecimal("60.00"), last.weightKg());
    }

    @Test
    void lastTimeIsNullForANewExercise() {
        assertNull(service.lastTime(bench.getId()));
    }

    @Test
    void weekChartHasSevenDaysAndCountsOnlyCompleted() throws Exception {
        workoutDao.addWorkout(LocalDate.now(), WorkoutStatus.COMPLETED);
        workoutDao.addWorkout(LocalDate.now(), WorkoutStatus.IN_PROGRESS);
        int[] week = service.completedPerDayThisWeek();
        assertEquals(7, week.length);
        assertEquals(1, week[LocalDate.now().getDayOfWeek().getValue() - 1]);
    }

    @Test
    void reportNeedsFromBeforeTo() {
        assertThrows(ValidationException.class, () -> service.report("2026-12-01", "2026-11-01"));
    }
}
