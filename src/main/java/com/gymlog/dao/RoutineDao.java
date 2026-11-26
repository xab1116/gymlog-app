package com.gymlog.dao;

import com.gymlog.model.Routine;
import com.gymlog.model.RoutineItem;

import java.util.List;

/** What the service layer needs from the routine and routine_exercise tables. Implemented with JDBC. */
public interface RoutineDao {
    /** Every routine with its exercises, ordered by name. */
    List<Routine> findAll();

    /** One routine with its exercises, or null. */
    Routine findById(int id);

    /** The routine with exactly this name (any case), or null. */
    Routine findByName(String name);

    /** @return the new routine id */
    int insert(String name);

    /** @return false if no routine has that id */
    boolean rename(int id, String name);

    /** Deletes the routine and its exercises. Workouts started from it keep their name. @return false if not found */
    boolean delete(int id);

    /** Replaces the routine's exercises with this list, in this order, in one transaction. */
    void saveItems(int routineId, List<RoutineItem> items);
}
