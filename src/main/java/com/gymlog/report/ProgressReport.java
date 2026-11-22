package com.gymlog.report;

import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Completed workouts and training volume per muscle group for one day. */
public class ProgressReport {
    private final LocalDate date;
    private final int workoutCount;
    private final BigDecimal totalVolume;
    private final Map<String, BigDecimal> volumeByMuscle = new TreeMap<>();

    public ProgressReport(LocalDate date, List<Workout> completedWorkouts) {
        this.date = date;
        this.workoutCount = completedWorkouts.size();
        BigDecimal sum = BigDecimal.ZERO;
        for (Workout workout : completedWorkouts) {
            for (WorkoutSet set : workout.getSets()) {
                volumeByMuscle.merge(set.getExercise().getMuscleGroup(), set.volume(), BigDecimal::add);
                sum = sum.add(set.volume());
            }
        }
        this.totalVolume = sum;
    }

    public LocalDate getDate() { return date; }
    public int getWorkoutCount() { return workoutCount; }
    public BigDecimal getTotalVolume() { return totalVolume; }
    public Map<String, BigDecimal> getVolumeByMuscle() { return volumeByMuscle; }

    /** Plain text for the report window. */
    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Progress report for ").append(date).append("\n");
        sb.append("Completed workouts: ").append(workoutCount).append("\n\n");
        for (Map.Entry<String, BigDecimal> e : volumeByMuscle.entrySet()) {
            sb.append(String.format("%-20s %10s%n", e.getKey(), e.getValue().toPlainString()));
        }
        sb.append(String.format("%n%-20s %10s%n", "TOTAL", totalVolume.toPlainString()));
        return sb.toString();
    }
}
