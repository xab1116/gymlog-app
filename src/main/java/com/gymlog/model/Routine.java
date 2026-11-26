package com.gymlog.model;

import java.util.List;

/** A saved plan (tables routine and routine_exercise): a name and an ordered list of exercises with targets. */
public record Routine(int id, String name, List<RoutineItem> items) {
    /** Shown in lists and drop-downs. */
    @Override
    public String toString() {
        return name;
    }
}
