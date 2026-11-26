package com.gymlog.model;

/**
 * One exercise in the library (table exercise).
 * The exercise points to a muscle; the muscle's name and group are read along with it, so every screen can show them.
 * equipment, level, category, and instructions come from the exercise database and may be null for your own exercises.
 */
public class Exercise {
    private final int id;
    private final String name;
    private final int muscleId;
    private final String muscle;
    private final String muscleGroup;
    private final String equipment;
    private final String level;
    private final String category;
    private final String instructions;
    private final boolean active;

    public Exercise(int id, String name, Muscle muscle, String equipment, String level, String category,
                    String instructions, boolean active) {
        this.id = id;
        this.name = name;
        this.muscleId = muscle.id();
        this.muscle = muscle.name();
        this.muscleGroup = muscle.group();
        this.equipment = equipment;
        this.level = level;
        this.category = category;
        this.instructions = instructions;
        this.active = active;
    }

    /** A plain exercise with no equipment, level, category, or instructions (used for your own exercises). */
    public Exercise(int id, String name, Muscle muscle, boolean active) {
        this(id, name, muscle, null, null, null, null, active);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getMuscleId() { return muscleId; }
    public String getMuscle() { return muscle; }
    public String getMuscleGroup() { return muscleGroup; }
    public String getEquipment() { return equipment; }
    public String getLevel() { return level; }
    public String getCategory() { return category; }
    public String getInstructions() { return instructions; }
    public boolean isActive() { return active; }

    /** Shown in the exercise drop-down on the Workout tab. */
    @Override
    public String toString() {
        return name + " (" + muscle + ")";
    }
}
