package com.gymlog.model;

import java.math.BigDecimal;

/**
 * The four totals shown on the dashboard cards. Only COMPLETED workouts are counted.
 * Read with one aggregate query; nothing here is stored in a table.
 */
public class DashboardStats {
    private final int workouts;
    private final int sets;
    private final int reps;
    private final BigDecimal kgLifted;                         // sum of reps x weight, same as "volume"

    public DashboardStats(int workouts, int sets, int reps, BigDecimal kgLifted) {
        this.workouts = workouts;
        this.sets = sets;
        this.reps = reps;
        this.kgLifted = kgLifted;
    }

    public int getWorkouts() { return workouts; }
    public int getSets() { return sets; }
    public int getReps() { return reps; }
    public BigDecimal getKgLifted() { return kgLifted; }
}
