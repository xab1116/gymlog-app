package com.gymlog.report;

import com.gymlog.model.WorkoutSet;
import com.gymlog.util.TextFormat;
import com.gymlog.util.Units;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Personal records and training volume for a date range.
 * Only sets from COMPLETED workouts are passed in.
 */
public class ProgressReport {
    private final LocalDate from;
    private final LocalDate to;
    private final int workoutCount;
    private final int setCount;
    private final BigDecimal totalVolume;
    private final Map<String, BigDecimal> personalRecords = new TreeMap<>();   // exercise -> heaviest kg
    private final Map<String, BigDecimal> volumeByMuscle = new TreeMap<>();    // muscle group -> reps x kg

    public ProgressReport(LocalDate from, LocalDate to, List<WorkoutSet> completedSets) {
        this.from = from;
        this.to = to;
        this.setCount = completedSets.size();
        Set<Integer> workoutIds = new HashSet<>();             // a Set counts each workout once
        BigDecimal sum = BigDecimal.ZERO;
        for (WorkoutSet set : completedSets) {
            workoutIds.add(set.getWorkoutId());
            personalRecords.merge(set.getExercise().getName(), set.getWeightKg(), BigDecimal::max);
            volumeByMuscle.merge(set.getExercise().getMuscleGroup(), set.volume(), BigDecimal::add);
            sum = sum.add(set.volume());
        }
        this.workoutCount = workoutIds.size();
        this.totalVolume = sum;
    }

    public LocalDate getFrom() { return from; }
    public LocalDate getTo() { return to; }
    public int getWorkoutCount() { return workoutCount; }
    public int getSetCount() { return setCount; }
    public BigDecimal getTotalVolume() { return totalVolume; }
    public Map<String, BigDecimal> getPersonalRecords() { return personalRecords; }
    public Map<String, BigDecimal> getVolumeByMuscle() { return volumeByMuscle; }

    /** Plain text for the report window. */
    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Progress report: ").append(from).append(" to ").append(to).append("\n");
        if (setCount == 0) {                                   // empty state: no table of zeros
            sb.append("\nNo completed workouts in this date range.\n")
              .append("Try a wider range, or finish a workout first.\n");
            return sb.toString();
        }
        sb.append(TextFormat.plural(workoutCount, "completed workout")).append(", ")
          .append(TextFormat.plural(setCount, "set")).append("\n\n");

        // %-80s: names can be up to 80 characters (BR-01), so the numbers always line up.
        // %16s: right-aligned, wide enough for the largest total.
        sb.append("PERSONAL RECORDS (heaviest " + Units.label() + ")\n");
        for (Map.Entry<String, BigDecimal> e : personalRecords.entrySet()) {
            sb.append(String.format("  %-80s %16s%n", e.getKey(), TextFormat.weight(e.getValue())));
        }

        sb.append("\nVOLUME BY MUSCLE GROUP (reps x " + Units.label() + ")\n");
        for (Map.Entry<String, BigDecimal> e : volumeByMuscle.entrySet()) {
            sb.append(String.format("  %-80s %16s%n", e.getKey(), TextFormat.weight(e.getValue())));
        }
        sb.append(String.format("%n  %-80s %16s%n", "TOTAL", TextFormat.weight(totalVolume)));
        return sb.toString();
    }
}
