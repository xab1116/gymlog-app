package com.gymlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One gym session (table workout).
 * setCount and totalVolume are summary values read from workout_set; they are not stored columns.
 */
public class Workout {
    private final int id;
    private final LocalDate date;
    private final WorkoutStatus status;
    private final int setCount;
    private final BigDecimal totalVolume;

    public Workout(int id, LocalDate date, WorkoutStatus status, int setCount, BigDecimal totalVolume) {
        this.id = id;
        this.date = date;
        this.status = status;
        this.setCount = setCount;
        this.totalVolume = totalVolume;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public WorkoutStatus getStatus() { return status; }
    public int getSetCount() { return setCount; }
    public BigDecimal getTotalVolume() { return totalVolume; }
}
