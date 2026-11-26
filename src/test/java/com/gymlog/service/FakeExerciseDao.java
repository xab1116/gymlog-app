package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.model.Exercise;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** An in-memory ExerciseDao, so the service rules can be tested without MySQL. */
class FakeExerciseDao implements ExerciseDao {
    final Map<Integer, Exercise> rows = new LinkedHashMap<>();
    final Set<Integer> usedInSets = new HashSet<>();
    private int nextId = 1;

    @Override
    public List<Exercise> findAll() {
        return new ArrayList<>(rows.values());
    }

    @Override
    public List<Exercise> search(String keyword, String muscleGroup) {
        List<Exercise> found = new ArrayList<>();
        for (Exercise e : rows.values()) {
            boolean nameOk = e.getName().toLowerCase().contains(keyword.toLowerCase());
            boolean groupOk = muscleGroup.isEmpty() || e.getMuscleGroup().equals(muscleGroup);
            if (nameOk && groupOk) {
                found.add(e);
            }
        }
        return found;
    }

    @Override
    public Exercise findById(int id) {
        return rows.get(id);
    }

    @Override
    public Exercise findByName(String name) {
        for (Exercise e : rows.values()) {
            if (e.getName().equalsIgnoreCase(name)) {           // like MySQL's case-insensitive comparison
                return e;
            }
        }
        return null;
    }

    @Override
    public int insert(Exercise exercise) {
        int id = nextId++;
        rows.put(id, new Exercise(id, exercise.getName(), exercise.getMuscleGroup(), exercise.isActive()));
        return id;
    }

    @Override
    public boolean update(Exercise exercise) {
        if (!rows.containsKey(exercise.getId())) {
            return false;
        }
        rows.put(exercise.getId(), exercise);
        return true;
    }

    @Override
    public boolean delete(int id) {
        return rows.remove(id) != null;
    }

    @Override
    public boolean isUsedInSets(int id) {
        return usedInSets.contains(id);
    }
}
