package com.gymlog.model;

/**
 * One muscle (a subgroup) and the group it belongs to, e.g. Biceps in Arms (tables muscle and muscle_group).
 * A record: Java writes the constructor and the getters id(), name(), and group() for us.
 */
public record Muscle(int id, String name, String group) {
    /** Shown in the drop-downs. */
    @Override
    public String toString() {
        return name;
    }
}
