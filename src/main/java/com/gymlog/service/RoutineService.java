package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.dao.RoutineDao;
import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import com.gymlog.model.Routine;
import com.gymlog.model.RoutineItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Business rules for routines (BR-10): a unique name of at most 60 characters, at most 15 exercises,
 * each exercise once, active exercises only, and targets of 1 to 10 sets of 1 to 50 reps.
 */
public class RoutineService {
    public static final int MAX_NAME_LENGTH = 60;
    public static final int MAX_ITEMS = 15;
    public static final int MIN_SETS = 1;
    public static final int MAX_SETS = 10;

    private final RoutineDao dao;
    private final ExerciseDao exerciseDao;

    public RoutineService(RoutineDao dao, ExerciseDao exerciseDao) {
        this.dao = dao;
        this.exerciseDao = exerciseDao;
    }

    public List<Routine> findAll() {
        return dao.findAll();
    }

    public Routine find(int id) throws NotFoundException {
        Routine routine = dao.findById(id);
        if (routine == null) {
            throw new NotFoundException("Routine not found.");
        }
        return routine;
    }

    /** @return the new routine's id */
    public int create(String name) throws ValidationException {
        String n = validName(name);
        if (dao.findByName(n) != null) {
            throw new ValidationException("A routine with this name already exists.");
        }
        return dao.insert(n);
    }

    public void rename(int id, String name) throws ValidationException, NotFoundException {
        String n = validName(name);
        Routine sameName = dao.findByName(n);
        if (sameName != null && sameName.id() != id) {
            throw new ValidationException("A routine with this name already exists.");
        }
        if (!dao.rename(id, n)) {
            throw new NotFoundException("Routine not found.");
        }
    }

    public void delete(int id) throws NotFoundException {
        if (!dao.delete(id)) {
            throw new NotFoundException("Routine not found.");
        }
    }

    public void addExercise(int routineId, Exercise selected, String setsText, String repsText)
            throws ValidationException, DomainException, NotFoundException {
        Routine routine = find(routineId);
        if (selected == null) {
            throw new ValidationException("Choose an exercise.");
        }
        int sets = parseSets(setsText);
        int reps = WorkoutService.parseReps(repsText);
        Exercise exercise = exerciseDao.findById(selected.getId());
        if (exercise == null) {
            throw new NotFoundException("Exercise not found.");
        }
        if (!exercise.isActive()) {
            throw new DomainException("This exercise is inactive. Choose another one.");
        }
        List<RoutineItem> items = new ArrayList<>(routine.items());
        if (items.stream().anyMatch(item -> item.exercise().getId() == exercise.getId())) {
            throw new DomainException(exercise.getName() + " is already in this routine.");
        }
        if (items.size() >= MAX_ITEMS) {
            throw new DomainException("A routine can have at most " + MAX_ITEMS + " exercises.");
        }
        items.add(new RoutineItem(exercise, sets, reps));
        dao.saveItems(routineId, items);
    }

    public void updateTarget(int routineId, int index, String setsText, String repsText)
            throws ValidationException, NotFoundException {
        Routine routine = find(routineId);
        List<RoutineItem> items = new ArrayList<>(routine.items());
        RoutineItem item = itemAt(items, index);
        items.set(index, new RoutineItem(item.exercise(), parseSets(setsText), WorkoutService.parseReps(repsText)));
        dao.saveItems(routineId, items);
    }

    public void removeExercise(int routineId, int index) throws NotFoundException {
        List<RoutineItem> items = new ArrayList<>(find(routineId).items());
        itemAt(items, index);
        items.remove(index);
        dao.saveItems(routineId, items);
    }

    /** Moves an exercise up (delta -1) or down (+1). Moving past the first or last place changes nothing. */
    public void moveExercise(int routineId, int index, int delta) throws NotFoundException {
        List<RoutineItem> items = new ArrayList<>(find(routineId).items());
        itemAt(items, index);
        int target = index + delta;
        if (target < 0 || target >= items.size()) {
            return;
        }
        items.add(target, items.remove(index));
        dao.saveItems(routineId, items);
    }

    public static int parseSets(String text) throws ValidationException {
        try {
            int sets = Integer.parseInt(text == null ? "" : text.trim());
            if (sets >= MIN_SETS && sets <= MAX_SETS) {
                return sets;
            }
        } catch (NumberFormatException e) {
            // falls through to the same message as an out-of-range number
        }
        throw new ValidationException("Sets must be a whole number from " + MIN_SETS + " to " + MAX_SETS + ".");
    }

    private static RoutineItem itemAt(List<RoutineItem> items, int index) throws NotFoundException {
        if (index < 0 || index >= items.size()) {
            throw new NotFoundException("That exercise is no longer in the routine.");
        }
        return items.get(index);
    }

    private static String validName(String name) throws ValidationException {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty()) {
            throw new ValidationException("Routine name is required.");
        }
        if (n.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Routine name must be " + MAX_NAME_LENGTH + " characters or fewer.");
        }
        return n;
    }
}
