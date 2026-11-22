package com.gymlog.model;

/** One exercise in the exercise list (table exercise). */
public class Exercise {
    private final int id;
    private final String name;
    private final String muscleGroup;
    private final boolean active;

    public Exercise(int id, String name, String muscleGroup, boolean active) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.active = active;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getMuscleGroup() { return muscleGroup; }
    public boolean isActive() { return active; }

    /** Shown in the exercise drop-down on the Workout tab. */
    @Override
    public String toString() {
        return name + " (" + muscleGroup + ")";
    }
}
