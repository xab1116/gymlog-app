package com.gymlog.service;

import com.gymlog.dao.ExerciseDao;
import com.gymlog.exception.DomainException;
import com.gymlog.exception.NotFoundException;
import com.gymlog.exception.ValidationException;
import com.gymlog.model.Exercise;
import com.gymlog.model.Muscle;
import com.gymlog.util.ExerciseNames;

import java.util.List;

/**
 * Business rules for exercises: BR-01 (unique, non-blank name; a muscle that belongs to the chosen group)
 * and BR-07 (no delete once used).
 */
public class ExerciseService {
    /** Equipment choices, the same names the exercise database uses. Empty means "not set". */
    public static final List<String> EQUIPMENT = List.of("Barbell", "Dumbbell", "Cable", "Machine", "Kettlebells",
            "Bands", "Body Only", "E-Z Curl Bar", "Medicine Ball", "Exercise Ball", "Foam Roll", "Other");
    private static final int MAX_NAME_LENGTH = 80;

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

    /** Blank keyword, group, or muscle means "no filter" for that field. */
    public List<Exercise> search(String keyword, String muscleGroup, String muscle) {
        return dao.search(clean(keyword), clean(muscleGroup), clean(muscle));
    }

    /** Every muscle with its group (Biceps in Arms, ...), read from the database. */
    public List<Muscle> muscles() {
        return dao.findMuscles();
    }

    /** The group names in their usual order (Chest, Back, Shoulders, Arms, Legs, Core). */
    public static List<String> groupsOf(List<Muscle> muscles) {
        return muscles.stream().map(Muscle::group).distinct().toList();
    }

    /** The muscles of one group, for the second drop-down. */
    public static List<Muscle> musclesOf(List<Muscle> muscles, String group) {
        return muscles.stream().filter(m -> m.group().equals(group)).toList();
    }

    public void add(String name, String muscleGroup, String muscle, String equipment, boolean active)
            throws ValidationException {
        String n = validName(name);
        Muscle m = validMuscle(muscleGroup, muscle);
        String eq = validEquipment(equipment);
        if (dao.findByName(n) != null) {                       // BR-01
            throw new ValidationException("An exercise with this name already exists.");
        }
        dao.insert(new Exercise(0, n, m, eq, null, null, null, active));
    }

    /** Changes name, muscle, equipment, and Active. Level, category, and instructions are kept as they are. */
    public void update(int id, String name, String muscleGroup, String muscle, String equipment, boolean active)
            throws ValidationException, NotFoundException {
        String n = validName(name);
        Muscle m = validMuscle(muscleGroup, muscle);
        String eq = validEquipment(equipment);
        Exercise existing = dao.findById(id);
        if (existing == null) {
            throw new NotFoundException("Exercise not found.");
        }
        Exercise sameName = dao.findByName(n);
        if (sameName != null && sameName.getId() != id) {      // BR-01, but renaming to itself is fine
            throw new ValidationException("An exercise with this name already exists.");
        }
        Exercise changed = new Exercise(id, n, m, eq, existing.getLevel(), existing.getCategory(),
                existing.getInstructions(), active);
        if (!dao.update(changed)) {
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

    /** BR-01: required, at most 80 characters, and spelled the same way as the library (Pull-Up, Hammer Curl). */
    private static String validName(String name) throws ValidationException {
        String n = clean(name);
        n = n.isEmpty() ? n : ExerciseNames.normalize(n);
        if (n.isEmpty()) {
            throw new ValidationException("Exercise name is required.");
        }
        if (n.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Exercise name must be " + MAX_NAME_LENGTH + " characters or fewer.");
        }
        return n;
    }

    /** BR-01: the muscle must exist and belong to the chosen group (no Biceps under Legs). */
    private Muscle validMuscle(String muscleGroup, String muscle) throws ValidationException {
        String g = clean(muscleGroup);
        String name = clean(muscle);
        List<Muscle> all = dao.findMuscles();
        if (!groupsOf(all).contains(g)) {
            throw new ValidationException("Choose a muscle group from the list.");
        }
        for (Muscle m : all) {
            if (m.name().equals(name)) {
                if (!m.group().equals(g)) {
                    throw new ValidationException(m.name() + " is not part of " + g + ". Choose a muscle from that group.");
                }
                return m;
            }
        }
        throw new ValidationException("Choose a muscle from the list.");
    }

    private static String validEquipment(String equipment) throws ValidationException {
        String e = clean(equipment);
        if (e.isEmpty()) {
            return null;
        }
        if (!EQUIPMENT.contains(e)) {
            throw new ValidationException("Choose equipment from the list.");
        }
        return e;
    }
}
