package com.gymlog.dao;

import com.gymlog.model.Exercise;

import java.util.List;

/** What the service layer needs from the exercise table. Implemented with JDBC. */
public interface ExerciseDao {
    List<Exercise> findAll();

    /** Name contains keyword; muscleGroup "" means all groups. */
    List<Exercise> search(String keyword, String muscleGroup);

    /** One exercise, or null. */
    Exercise findById(int id);

    /** One exercise with exactly this name, or null. */
    Exercise findByName(String name);

    /** @return the new exercise id */
    int insert(Exercise exercise);

    /** @return false if no row has that id */
    boolean update(Exercise exercise);

    /** @return false if no row has that id */
    boolean delete(int id);

    /** True if at least one logged set uses this exercise. */
    boolean isUsedInSets(int id);
}
