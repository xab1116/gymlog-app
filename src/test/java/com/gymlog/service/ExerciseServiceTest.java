package com.gymlog.service;

import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Business rules BR-01 and BR-07, tested against an in-memory DAO. */
class ExerciseServiceTest {
    private FakeExerciseDao dao;
    private ExerciseService service;

    @BeforeEach
    void setUp() throws Exception {
        dao = new FakeExerciseDao();
        service = new ExerciseService(dao);
        service.add("Bench Press", "Chest", true);
    }

    @Test
    void addTrimsTheName() throws Exception {
        service.add("  Squat  ", "Legs", true);
        assertEquals("Squat", dao.findByName("Squat").getName());
    }

    @Test
    @DisplayName("BR-01: a duplicate name is refused, ignoring case")
    void duplicateNameIsRefused() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.add("bench press", "Chest", true));
        assertEquals("An exercise with this name already exists.", e.getMessage());
    }

    @Test
    void blankNameIsRefused() {
        assertThrows(ValidationException.class, () -> service.add("   ", "Chest", true));
    }

    @Test
    void nameOver50CharactersIsRefused() {
        assertThrows(ValidationException.class, () -> service.add("x".repeat(51), "Chest", true));
        assertDoesNotThrow(() -> service.add("y".repeat(50), "Chest", true));
    }

    @Test
    void muscleGroupMustBeFromTheList() {
        assertThrows(ValidationException.class, () -> service.add("Neck Curl", "Neck", true));
    }

    @Test
    void renamingToItsOwnNameIsAllowed() {
        int id = dao.findByName("Bench Press").getId();
        assertDoesNotThrow(() -> service.update(id, "Bench Press", "Chest", false));
        assertEquals(false, dao.findById(id).isActive());
    }

    @Test
    void renamingToAnotherExercisesNameIsRefused() throws Exception {
        service.add("Squat", "Legs", true);
        int id = dao.findByName("Squat").getId();
        assertThrows(ValidationException.class, () -> service.update(id, "BENCH PRESS", "Legs", true));
    }

    @Test
    void updatingAMissingExerciseSaysNotFound() {
        assertThrows(NotFoundException.class, () -> service.update(999, "Row", "Back", true));
    }

    @Test
    @DisplayName("BR-07: an exercise with logged sets cannot be deleted")
    void usedExerciseCannotBeDeleted() {
        int id = dao.findByName("Bench Press").getId();
        dao.usedInSets.add(id);
        assertThrows(DomainException.class, () -> service.delete(id));
    }

    @Test
    void unusedExerciseCanBeDeleted() throws Exception {
        int id = dao.findByName("Bench Press").getId();
        service.delete(id);
        assertEquals(0, service.findAll().size());
        assertThrows(NotFoundException.class, () -> service.delete(id));
    }

    @Test
    void findActiveSkipsInactiveExercises() throws Exception {
        service.add("Old Move", "Arms", false);
        assertEquals(1, service.findActive().size());
        assertEquals(2, service.findAll().size());
    }

    @Test
    void searchFiltersByNameAndGroup() throws Exception {
        service.add("Barbell Row", "Back", true);
        assertEquals(1, service.search("row", "").size());
        assertEquals(1, service.search("", "Chest").size());
        assertEquals(2, service.search("", "").size());
    }
}
