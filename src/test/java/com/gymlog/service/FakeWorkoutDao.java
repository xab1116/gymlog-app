package com.gymlog.service;

import com.gymlog.dao.WorkoutDao;
import com.gymlog.model.DashboardStats;
import com.gymlog.model.LastSet;
import com.gymlog.model.LoggedSet;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** An in-memory WorkoutDao that behaves like JdbcWorkoutDao, so the service rules can be tested without MySQL. */
class FakeWorkoutDao implements WorkoutDao {
    private record Row(int id, LocalDate date, WorkoutStatus status, String name, Integer routineId,
                       LocalDateTime startedAt, LocalDateTime finishedAt) {
    }

    private record SetRow(int id, int workoutId, int exerciseId, int reps, BigDecimal weightKg) {
    }

    private final Map<Integer, Row> workouts = new LinkedHashMap<>();
    private final Map<Integer, SetRow> sets = new LinkedHashMap<>();
    private final Map<Integer, List<Integer>> cards = new HashMap<>();    // workout id -> exercise ids in order
    private final FakeExerciseDao exercises;
    private int nextWorkoutId = 1;
    private int nextSetId = 1;

    FakeWorkoutDao(FakeExerciseDao exercises) {
        this.exercises = exercises;
    }

    /** Test helper: a workout on any date, with any status. */
    int addWorkout(LocalDate date, WorkoutStatus status) {
        int id = nextWorkoutId++;
        workouts.put(id, new Row(id, date, status, null, null, null, null));
        return id;
    }

    @Override
    public int insert(LocalDateTime startedAt, String name, Integer routineId) {
        int id = nextWorkoutId++;
        workouts.put(id, new Row(id, startedAt.toLocalDate(), WorkoutStatus.IN_PROGRESS, name, routineId, startedAt, null));
        return id;
    }

    @Override
    public Workout findById(int id) {
        Row row = workouts.get(id);
        return row == null ? null : summary(row);
    }

    @Override
    public Workout findInProgress() {
        for (Row row : workouts.values()) {
            if (row.status() == WorkoutStatus.IN_PROGRESS) {
                return summary(row);
            }
        }
        return null;
    }

    @Override
    public List<Workout> findAll() {
        return findByDate(LocalDate.MIN, LocalDate.MAX);
    }

    @Override
    public List<Workout> findByDate(LocalDate from, LocalDate to) {
        List<Workout> list = new ArrayList<>();
        for (Row row : workouts.values()) {
            if (!row.date().isBefore(from) && !row.date().isAfter(to)) {
                list.add(summary(row));
            }
        }
        list.sort(Comparator.comparing(Workout::getDate).thenComparing(Workout::getId).reversed());
        return list;
    }

    @Override
    public List<WorkoutSet> findSets(int workoutId) {
        List<WorkoutSet> list = new ArrayList<>();
        for (SetRow s : sets.values()) {
            if (s.workoutId() == workoutId) {
                list.add(new WorkoutSet(s.id(), s.workoutId(), exercises.findById(s.exerciseId()), s.reps(), s.weightKg()));
            }
        }
        return list;
    }

    @Override
    public int insertSet(int workoutId, int exerciseId, int reps, BigDecimal weightKg) {
        int id = nextSetId++;
        sets.put(id, new SetRow(id, workoutId, exerciseId, reps, weightKg));
        exercises.usedInSets.add(exerciseId);
        return id;
    }

    @Override
    public boolean updateSet(int workoutId, int setId, int reps, BigDecimal weightKg) {
        SetRow s = sets.get(setId);
        if (s == null || s.workoutId() != workoutId) {
            return false;
        }
        sets.put(setId, new SetRow(setId, workoutId, s.exerciseId(), reps, weightKg));
        return true;
    }

    @Override
    public LastSet findLastCompletedSet(int exerciseId) {
        LastSet best = null;
        LocalDate bestDate = null;
        int bestId = -1;
        for (SetRow s : sets.values()) {
            Row w = workouts.get(s.workoutId());
            if (s.exerciseId() != exerciseId || w.status() != WorkoutStatus.COMPLETED) {
                continue;
            }
            boolean newer = bestDate == null || w.date().isAfter(bestDate)
                    || (w.date().equals(bestDate) && s.id() > bestId);
            if (newer) {
                best = new LastSet(s.reps(), s.weightKg(), w.date());
                bestDate = w.date();
                bestId = s.id();
            }
        }
        return best;
    }

    @Override
    public boolean deleteSet(int workoutId, int setId) {
        SetRow s = sets.get(setId);
        if (s == null || s.workoutId() != workoutId) {
            return false;
        }
        sets.remove(setId);
        return true;
    }

    @Override
    public boolean finish(int id, LocalDateTime finishedAt) {
        Row row = workouts.get(id);
        if (row == null || row.status() != WorkoutStatus.IN_PROGRESS) {
            return false;
        }
        workouts.put(id, new Row(id, row.date(), WorkoutStatus.COMPLETED, row.name(), row.routineId(),
                row.startedAt(), finishedAt));
        return true;
    }

    @Override
    public List<Integer> findExerciseIds(int workoutId) {
        return new ArrayList<>(cards.getOrDefault(workoutId, List.of()));
    }

    @Override
    public boolean addExercise(int workoutId, int exerciseId) {
        List<Integer> list = cards.computeIfAbsent(workoutId, k -> new ArrayList<>());
        if (list.contains(exerciseId)) {
            return false;
        }
        list.add(exerciseId);
        return true;
    }

    @Override
    public boolean removeExercise(int workoutId, int exerciseId) {
        sets.values().removeIf(s -> s.workoutId() == workoutId && s.exerciseId() == exerciseId);
        return cards.getOrDefault(workoutId, new ArrayList<>()).remove(Integer.valueOf(exerciseId));
    }

    @Override
    public boolean delete(int id) {
        sets.values().removeIf(s -> s.workoutId() == id);
        cards.remove(id);
        return workouts.remove(id) != null;
    }

    @Override
    public List<LoggedSet> findCompletedLoggedSets() {
        List<LoggedSet> list = new ArrayList<>();
        for (SetRow s : sets.values()) {
            Row w = workouts.get(s.workoutId());
            if (w.status() == WorkoutStatus.COMPLETED) {
                list.add(new LoggedSet(exercises.findById(s.exerciseId()), s.reps(), s.weightKg(), w.date()));
            }
        }
        return list;
    }

    @Override
    public List<WorkoutSet> findCompletedSets(LocalDate from, LocalDate to) {
        List<WorkoutSet> list = new ArrayList<>();
        for (Workout w : findByDate(from, to)) {
            if (w.getStatus() == WorkoutStatus.COMPLETED) {
                list.addAll(findSets(w.getId()));
            }
        }
        return list;
    }

    @Override
    public DashboardStats findCompletedTotals() {
        int count = 0, setCount = 0, reps = 0;
        BigDecimal volume = BigDecimal.ZERO;
        for (Row row : workouts.values()) {
            if (row.status() == WorkoutStatus.COMPLETED) {
                count++;
                for (WorkoutSet s : findSets(row.id())) {
                    setCount++;
                    reps += s.getReps();
                    volume = volume.add(s.volume());
                }
            }
        }
        return new DashboardStats(count, setCount, reps, volume);
    }

    @Override
    public Map<LocalDate, Integer> countCompletedPerDay(LocalDate from, LocalDate to) {
        Map<LocalDate, Integer> perDay = new HashMap<>();
        for (Workout w : findByDate(from, to)) {
            if (w.getStatus() == WorkoutStatus.COMPLETED) {
                perDay.merge(w.getDate(), 1, Integer::sum);
            }
        }
        return perDay;
    }

    private Workout summary(Row row) {
        List<WorkoutSet> list = findSets(row.id());
        BigDecimal volume = BigDecimal.ZERO;
        for (WorkoutSet s : list) {
            volume = volume.add(s.volume());
        }
        return new Workout(row.id(), row.date(), row.status(), list.size(), volume, row.name(), row.routineId(),
                row.startedAt(), row.finishedAt());
    }
}
