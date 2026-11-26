package com.gymlog.model;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * One gym session (table workout).
 * setCount and totalVolume are summary values read from workout_set; they are not stored columns.
 * name and routineId are set when the workout was started from a routine; startedAt and finishedAt
 * give its duration (both are null for workouts logged before durations existed).
 */
public class Workout {
    private final int id;
    private final LocalDate date;
    private final WorkoutStatus status;
    private final int setCount;
    private final BigDecimal totalVolume;
    private final String name;
    private final Integer routineId;
    private final LocalDateTime startedAt;
    private final LocalDateTime finishedAt;

    public Workout(int id, LocalDate date, WorkoutStatus status, int setCount, BigDecimal totalVolume,
                   String name, Integer routineId, LocalDateTime startedAt, LocalDateTime finishedAt) {
        this.id = id;
        this.date = date;
        this.status = status;
        this.setCount = setCount;
        this.totalVolume = totalVolume;
        this.name = name;
        this.routineId = routineId;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    public int getId() { return id; }
    public LocalDate getDate() { return date; }
    public WorkoutStatus getStatus() { return status; }
    public int getSetCount() { return setCount; }
    public BigDecimal getTotalVolume() { return totalVolume; }
    public String getName() { return name; }
    public Integer getRoutineId() { return routineId; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public LocalDateTime getFinishedAt() { return finishedAt; }

    /** "Push Day", or "Workout" for an empty workout. */
    public String getDisplayName() {
        return name == null || name.isBlank() ? "Workout" : name;
    }

    /** Start to finish, or start to now while it is still going. Null if the start time is unknown. */
    public Duration duration(LocalDateTime now) {
        if (startedAt == null) {
            return null;
        }
        return Duration.between(startedAt, finishedAt != null ? finishedAt : now);
    }
}
