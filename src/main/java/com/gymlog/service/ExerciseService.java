package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;

import java.util.List;

/** Business rules for exercises: BR-01 (unique, non-blank name). */
public class ExerciseService {
    private final ExerciseDao dao;

    public ExerciseService(ExerciseDao dao) {
        this.dao = dao;
    }

    public List<Exercise> findAll() {
        return dao.findAll();
    }

    public void add(String name, String muscleGroup) throws ValidationException {
        String n = clean(name);
        String g = clean(muscleGroup);
        validate(n, g);
        if (dao.findByName(n) != null) {
            throw new ValidationException("An exercise with this name already exists.");
        }
        dao.insert(new Exercise(0, n, g, true));
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }

    private static void validate(String name, String muscleGroup) throws ValidationException {
        if (name.isEmpty()) {
            throw new ValidationException("Name is required.");
        }
        if (name.length() > 50) {
            throw new ValidationException("Name must be 50 characters or fewer.");
        }
        if (muscleGroup.isEmpty()) {
            throw new ValidationException("Muscle group is required.");
        }
        if (muscleGroup.length() > 20) {
            throw new ValidationException("Muscle group must be 20 characters or fewer.");
        }
    }
}
