package com.gymlog.service;

import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Business rules BR-01 (name and muscle) and BR-07, tested against an in-memory DAO. */
class ExerciseServiceTest {
    private FakeExerciseDao dao;
    private ExerciseService service;

    @BeforeEach
    void setUp() throws Exception {
        dao = new FakeExerciseDao();
        service = new ExerciseService(dao);
        service.add("Bench Press", "Chest", "Chest", "Barbell", true);
    }

    @Test
    void addStoresTheMuscleAndEquipment() throws Exception {
        service.add("  Hammer Curl  ", "Arms", "Biceps", "Dumbbell", true);
        Exercise e = dao.findByName("Hammer Curl");                 // the name is trimmed
        assertEquals("Biceps", e.getMuscle());
        assertEquals("Arms", e.getMuscleGroup());
        assertEquals("Dumbbell", e.getEquipment());
    }

    @Test
    void equipmentIsOptional() throws Exception {
        service.add("Push-Up", "Chest", "Chest", "", true);
        assertNull(dao.findByName("Push-Up").getEquipment());
    }

    @Test
    @DisplayName("BR-01: the muscle must belong to the chosen group")
    void muscleFromAnotherGroupIsRefused() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.add("Odd Curl", "Legs", "Biceps", "", true));
        assertEquals("Biceps is not part of Legs. Choose a muscle from that group.", e.getMessage());
    }

    @Test
    void unknownMuscleOrGroupIsRefused() {
        assertThrows(ValidationException.class, () -> service.add("X", "Arms", "Wings", "", true));
        assertThrows(ValidationException.class, () -> service.add("X", "Neck", "Biceps", "", true));
        assertThrows(ValidationException.class, () -> service.add("X", "", "", "", true));
    }

    @Test
    void unknownEquipmentIsRefused() {
        assertThrows(ValidationException.class, () -> service.add("X", "Arms", "Biceps", "Rocket", true));
    }

    @Test
    @DisplayName("BR-01: a duplicate name is refused, ignoring case")
    void duplicateNameIsRefused() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.add("bench press", "Chest", "Chest", "", true));
        assertEquals("An exercise with this name already exists.", e.getMessage());
    }

    @Test
    @DisplayName("BR-01: \"push up\" is the same exercise as \"Push-Up\"")
    void spellingVariantsAreDuplicates() throws Exception {
        service.add("Push-Up", "Chest", "Chest", "", true);
        assertThrows(ValidationException.class, () -> service.add("push up", "Chest", "Chest", "", true));
        assertThrows(ValidationException.class, () -> service.add("Pushups", "Chest", "Chest", "", true));
        service.add("hammer curls", "Arms", "Biceps", "Dumbbell", true);
        assertEquals("Hammer Curl", dao.findByName("Hammer Curl").getName());   // stored with the library spelling
    }

    @Test
    void blankNameIsRefused() {
        assertThrows(ValidationException.class, () -> service.add("   ", "Chest", "Chest", "", true));
    }

    @Test
    void nameOver80CharactersIsRefused() {
        assertThrows(ValidationException.class, () -> service.add("x".repeat(81), "Chest", "Chest", "", true));
        assertDoesNotThrow(() -> service.add("y".repeat(80), "Chest", "Chest", "", true));
    }

    @Test
    void editKeepsLevelCategoryAndInstructions() throws Exception {
        int id = dao.insert(new Exercise(0, "Skullcrusher", FakeExerciseDao.TRICEPS, "E-Z Curl Bar",
                "intermediate", "Strength", "Lower the bar to your forehead.", true));
        service.update(id, "Skull Crusher", "Arms", "Triceps", "Barbell", false);
        Exercise e = dao.findById(id);
        assertEquals("Skull Crusher", e.getName());
        assertEquals("Barbell", e.getEquipment());
        assertFalse(e.isActive());
        assertEquals("intermediate", e.getLevel());
        assertEquals("Strength", e.getCategory());
        assertEquals("Lower the bar to your forehead.", e.getInstructions());
    }

    @Test
    void editCannotMoveAnExerciseToAWrongGroup() {
        int id = dao.findByName("Bench Press").getId();
        assertThrows(ValidationException.class, () -> service.update(id, "Bench Press", "Legs", "Chest", "", true));
    }

    @Test
    void renamingToAnotherExercisesNameIsRefused() throws Exception {
        service.add("Squat", "Legs", "Quadriceps", "", true);
        int id = dao.findByName("Squat").getId();
        assertThrows(ValidationException.class,
                () -> service.update(id, "BENCH PRESS", "Legs", "Quadriceps", "", true));
    }

    @Test
    void updatingAMissingExerciseSaysNotFound() {
        assertThrows(NotFoundException.class, () -> service.update(999, "Row", "Back", "Lats", "", true));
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
        service.add("Old Move", "Arms", "Biceps", "", false);
        assertEquals(1, service.findActive().size());
        assertEquals(2, service.findAll().size());
    }

    @Test
    void searchFiltersByNameGroupAndMuscle() throws Exception {
        service.add("Barbell Row", "Back", "Lats", "Barbell", true);
        service.add("Barbell Curl", "Arms", "Biceps", "Barbell", true);
        service.add("Dips", "Arms", "Triceps", "Body Only", true);
        assertEquals(2, service.search("barbell", "", "").size());       // Barbell Row and Barbell Curl
        assertEquals(2, service.search("", "Arms", "").size());
        assertEquals(1, service.search("", "Arms", "Triceps").size());
        assertEquals(4, service.search("", "", "").size());
    }

    @Test
    void groupsAndMusclesComeFromTheCatalog() {
        List<String> groups = ExerciseService.groupsOf(service.muscles());
        assertEquals(List.of("Chest", "Back", "Arms", "Legs"), groups);
        assertTrue(ExerciseService.musclesOf(service.muscles(), "Arms").stream()
                .allMatch(m -> m.group().equals("Arms")));
        assertEquals(2, ExerciseService.musclesOf(service.muscles(), "Arms").size());
    }
}
