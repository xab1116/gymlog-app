package com.gymlog.dao;

import com.gymlog.model.Exercise;

import java.util.List;

/** What the service layer needs from the exercise table. Implemented with JDBC. */
public interface ExerciseDao {
    List<Exercise> findAll();

    Exercise findById(int id);

    Exercise findByName(String name);

    int insert(Exercise exercise);
}
