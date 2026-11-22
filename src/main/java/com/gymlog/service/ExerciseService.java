package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;

import java.util.List;

/** Business rules for exercises: BR-01 (unique, non-blank name) and BR-07 (no delete once used). */
public class ExerciseService {
    /** The only muscle groups allowed, so "chest" and "Chest" never become two groups. */
    public static final List<String> MUSCLE_GROUPS = List.of("Chest", "Back", "Legs", "Shoulders", "Arms", "Core");
    private static final int MAX_NAME_LENGTH = 50;

    private final ExerciseDao dao;

    public ExerciseService(ExerciseDao dao) {
        this.dao = dao;
    }

    public List<Exercise> findAll() {
        return dao.findAll();
    }

    /** Only active exercises, for the drop-down on the Workout tab. */
    public List<Exercise> findActive() {
        return dao.findAll().stream().filter(Exercise::isActive).toList();
    }

    /** Blank keyword or blank muscle group means "no filter". */
    public List<Exercise> search(String keyword, String muscleGroup) {
        return dao.search(clean(keyword), clean(muscleGroup));
    }

    public void add(String name, String muscleGroup, boolean active) throws ValidationException {
        String n = clean(name);
        String g = clean(muscleGroup);
        validate(n, g);
        if (dao.findByName(n) != null) {                       // BR-01
            throw new ValidationException("An exercise with this name already exists.");
        }
        dao.insert(new Exercise(0, n, g, active));
    }

    public void update(int id, String name, String muscleGroup, boolean active)
            throws ValidationException, NotFoundException {
        String n = clean(name);
        String g = clean(muscleGroup);
        validate(n, g);
        Exercise sameName = dao.findByName(n);
        if (sameName != null && sameName.getId() != id) {      // BR-01, but renaming to itself is fine
            throw new ValidationException("An exercise with this name already exists.");
        }
        if (!dao.update(new Exercise(id, n, g, active))) {
            throw new NotFoundException("Exercise not found.");
        }
    }

    /** BR-07: an exercise with logged sets is kept so old workouts still make sense. */
    public void delete(int id) throws DomainException, NotFoundException {
        if (dao.isUsedInSets(id)) {
            throw new DomainException("This exercise has logged sets. Untick Active instead of deleting it.");
        }
        if (!dao.delete(id)) {
            throw new NotFoundException("Exercise not found.");
        }
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }

    private static void validate(String name, String muscleGroup) throws ValidationException {
        if (name.isEmpty()) {
            throw new ValidationException("Exercise name is required.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Exercise name must be " + MAX_NAME_LENGTH + " characters or fewer.");
        }
        if (!MUSCLE_GROUPS.contains(muscleGroup)) {
            throw new ValidationException("Choose a muscle group from the list.");
        }
    }
}
