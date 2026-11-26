package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.model.Exercise;
import com.gymlog.model.Muscle;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** An in-memory ExerciseDao, so the service rules can be tested without MySQL. */
class FakeExerciseDao implements ExerciseDao {
    // a few muscles with the same ids and names as db/schema.sql
    static final Muscle CHEST = new Muscle(1, "Chest", "Chest");
    static final Muscle LATS = new Muscle(2, "Lats", "Back");
    static final Muscle BICEPS = new Muscle(8, "Biceps", "Arms");
    static final Muscle TRICEPS = new Muscle(9, "Triceps", "Arms");
    static final Muscle QUADS = new Muscle(11, "Quadriceps", "Legs");
    static final List<Muscle> MUSCLES = List.of(CHEST, LATS, BICEPS, TRICEPS, QUADS);

    final Map<Integer, Exercise> rows = new LinkedHashMap<>();
    final Set<Integer> usedInSets = new HashSet<>();
    private int nextId = 1;

    @Override
    public List<Exercise> findAll() {
        return new ArrayList<>(rows.values());
    }

    @Override
    public List<Exercise> search(String keyword, String muscleGroup, String muscle) {
        List<Exercise> found = new ArrayList<>();
        for (Exercise e : rows.values()) {
            boolean nameOk = e.getName().toLowerCase().contains(keyword.toLowerCase());
            boolean groupOk = muscleGroup.isEmpty() || e.getMuscleGroup().equals(muscleGroup);
            boolean muscleOk = muscle.isEmpty() || e.getMuscle().equals(muscle);
            if (nameOk && groupOk && muscleOk) {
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
    public List<Muscle> findMuscles() {
        return MUSCLES;
    }

    @Override
    public int insert(Exercise e) {
        int id = nextId++;
        rows.put(id, new Exercise(id, e.getName(), muscle(e.getMuscleId()), e.getEquipment(), e.getLevel(),
                e.getCategory(), e.getInstructions(), e.isActive()));
        return id;
    }

    /** Like the foreign key: the muscle id must exist. */
    private static Muscle muscle(int id) {
        return MUSCLES.stream().filter(m -> m.id() == id).findFirst()
                .orElseThrow(() -> new IllegalStateException("foreign key: no muscle " + id));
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
