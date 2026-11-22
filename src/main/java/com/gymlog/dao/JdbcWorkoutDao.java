package com.gymlog.dao;

import com.gymlog.exception.DataAccessException;
import com.gymlog.model.Exercise;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcWorkoutDao implements WorkoutDao {
    /** Workout columns plus the volume added up from its sets (volume is not a stored column). */
    private static final String WORKOUT_SELECT =
            "SELECT w.id, w.workout_date, w.status, COALESCE(SUM(s.reps * s.weight_kg), 0) AS volume "
            + "FROM workout w LEFT JOIN workout_set s ON s.workout_id = w.id ";
    private static final String WORKOUT_GROUP = " GROUP BY w.id, w.workout_date, w.status";

    @Override
    public int insert(Workout workout) {
        try (Connection con = DbConnection.getConnection()) {
            con.setAutoCommit(false);                       // start the transaction
            try {
                int workoutId = insertWorkoutRow(con, workout);
                insertSets(con, workoutId, workout);
                con.commit();                               // both parts saved together
                return workoutId;
            } catch (SQLException e) {
                con.rollback();                             // or neither is saved
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the workout", e);
        }
    }

    private int insertWorkoutRow(Connection con, Workout workout) throws SQLException {
        String sql = "INSERT INTO workout (workout_date, status) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(workout.getDate()));
            ps.setString(2, workout.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertSets(Connection con, int workoutId, Workout workout) throws SQLException {
        String sql = "INSERT INTO workout_set (workout_id, exercise_id, reps, weight_kg) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (WorkoutSet set : workout.getSets()) {
                ps.setInt(1, workoutId);
                ps.setInt(2, set.getExercise().getId());
                ps.setInt(3, set.getReps());
                ps.setBigDecimal(4, set.getWeightKg());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public List<Workout> findAll() {
        String sql = WORKOUT_SELECT + WORKOUT_GROUP + " ORDER BY w.id DESC";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return readWorkouts(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the workouts", e);
        }
    }

    @Override
    public List<Workout> findCompletedByDate(LocalDate date) {
        String sql = WORKOUT_SELECT + "WHERE w.status = 'COMPLETED' AND w.workout_date = ?" + WORKOUT_GROUP;
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            List<Workout> workouts = readWorkouts(ps);
            for (Workout workout : workouts) {
                loadSets(con, workout);                     // one small query per workout: simple, not fastest
            }
            return workouts;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the completed workouts", e);
        }
    }

    private void loadSets(Connection con, Workout workout) throws SQLException {
        String sql = "SELECT s.reps, s.weight_kg, e.id, e.name, e.muscle_group, e.active "
                + "FROM workout_set s JOIN exercise e ON e.id = s.exercise_id WHERE s.workout_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, workout.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Exercise exercise = new Exercise(rs.getInt("id"), rs.getString("name"),
                            rs.getString("muscle_group"), rs.getBoolean("active"));
                    workout.getSets().add(new WorkoutSet(exercise, rs.getInt("reps"), rs.getBigDecimal("weight_kg")));
                }
            }
        }
    }

    private static List<Workout> readWorkouts(PreparedStatement ps) throws SQLException {
        List<Workout> workouts = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                workouts.add(new Workout(rs.getInt("id"), rs.getDate("workout_date").toLocalDate(),
                        WorkoutStatus.valueOf(rs.getString("status")), rs.getBigDecimal("volume")));
            }
        }
        return workouts;
    }
}
