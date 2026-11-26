package com.gymlog.service;

import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import com.gymlog.model.Routine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** BR-10: routine names, at most 15 exercises, each once, active only, targets 1-10 sets of 1-50 reps. */
class RoutineServiceTest {
    private FakeExerciseDao exerciseDao;
    private RoutineService service;
    private int routineId;
    private Exercise bench;
    private Exercise curl;

    @BeforeEach
    void setUp() throws Exception {
        exerciseDao = new FakeExerciseDao();
        service = new RoutineService(new FakeRoutineDao(), exerciseDao);
        bench = exerciseDao.findById(exerciseDao.insert(new Exercise(0, "Bench Press", FakeExerciseDao.CHEST, true)));
        curl = exerciseDao.findById(exerciseDao.insert(new Exercise(0, "Barbell Curl", FakeExerciseDao.BICEPS, true)));
        routineId = service.create("Push Day");
    }

    private List<String> names() throws Exception {
        return service.find(routineId).items().stream().map(i -> i.exercise().getName()).toList();
    }

    @Test
    void nameIsRequiredUniqueAndShort() {
        assertThrows(ValidationException.class, () -> service.create("  "));
        assertThrows(ValidationException.class, () -> service.create("push day"));
        assertThrows(ValidationException.class, () -> service.create("x".repeat(61)));
    }

    @Test
    void renameKeepsTheExercises() throws Exception {
        service.addExercise(routineId, bench, "4", "8");
        service.rename(routineId, "Chest Day");
        Routine r = service.find(routineId);
        assertEquals("Chest Day", r.name());
        assertEquals(1, r.items().size());
        assertThrows(NotFoundException.class, () -> service.rename(999, "Anything"));
    }

    @Test
    void exercisesKeepTheirOrderAndTargets() throws Exception {
        service.addExercise(routineId, bench, "4", "8");
        service.addExercise(routineId, curl, "3", "12");
        assertEquals(List.of("Bench Press", "Barbell Curl"), names());
        assertEquals(12, service.find(routineId).items().get(1).targetReps());
    }

    @Test
    void anExerciseIsOnlyOnceInARoutine() throws Exception {
        service.addExercise(routineId, bench, "4", "8");
        assertThrows(DomainException.class, () -> service.addExercise(routineId, bench, "3", "10"));
    }

    @Test
    void inactiveExercisesCannotBeAdded() {
        Exercise old = exerciseDao.findById(exerciseDao.insert(new Exercise(0, "Old", FakeExerciseDao.LATS, false)));
        assertThrows(DomainException.class, () -> service.addExercise(routineId, old, "3", "10"));
    }

    @Test
    void atMostFifteenExercises() throws Exception {
        for (int i = 0; i < RoutineService.MAX_ITEMS; i++) {
            Exercise e = exerciseDao.findById(exerciseDao.insert(new Exercise(0, "Move " + i, FakeExerciseDao.LATS, true)));
            service.addExercise(routineId, e, "3", "10");
        }
        assertThrows(DomainException.class, () -> service.addExercise(routineId, bench, "3", "10"));
    }

    @ParameterizedTest(name = "sets \"{0}\" is refused")
    @ValueSource(strings = {"0", "11", "abc", ""})
    void badSetsAreRefused(String sets) {
        assertThrows(ValidationException.class, () -> service.addExercise(routineId, bench, sets, "8"));
    }

    @Test
    void badRepsAreRefused() {
        assertThrows(ValidationException.class, () -> service.addExercise(routineId, bench, "3", "51"));
    }

    @Test
    void moveUpDownAndRemove() throws Exception {
        service.addExercise(routineId, bench, "4", "8");
        service.addExercise(routineId, curl, "3", "12");
        service.moveExercise(routineId, 1, -1);
        assertEquals(List.of("Barbell Curl", "Bench Press"), names());
        service.moveExercise(routineId, 0, -1);                // already first: nothing changes
        assertEquals(List.of("Barbell Curl", "Bench Press"), names());
        service.updateTarget(routineId, 1, "5", "5");
        assertEquals(5, service.find(routineId).items().get(1).targetSets());
        service.removeExercise(routineId, 0);
        assertEquals(List.of("Bench Press"), names());
        assertThrows(NotFoundException.class, () -> service.removeExercise(routineId, 5));
    }

    @Test
    void deleteRemovesTheRoutine() throws Exception {
        service.delete(routineId);
        assertThrows(NotFoundException.class, () -> service.find(routineId));
        assertThrows(NotFoundException.class, () -> service.delete(routineId));
    }
}
