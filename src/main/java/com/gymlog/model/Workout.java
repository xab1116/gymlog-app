package com.gymlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** One gym session (table workout) with its sets. */
public class Workout {
    private final int id;
    private final LocalDate date;
    private final WorkoutStatus status;
    private BigDecimal totalVolume;
    private final List<WorkoutSet> sets = new ArrayList<>();

    public Workout(int id, LocalDate date, WorkoutStatus status, BigDecimal totalVolume) {
        this.id = id;
        this.date = date;
        this.status = status;
        this.totalVolume = totalVolume;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public WorkoutStatus getStatus() { return status; }
    public BigDecimal getTotalVolume() { return totalVolume; }
    public List<WorkoutSet> getSets() { return sets; }

    /** Adds up reps x weight of every set. Call this after the sets are filled in. */
    public void recalculateVolume() {
        BigDecimal sum = BigDecimal.ZERO;
        for (WorkoutSet set : sets) {
            sum = sum.add(set.volume());
        }
        totalVolume = sum;
    }
}
