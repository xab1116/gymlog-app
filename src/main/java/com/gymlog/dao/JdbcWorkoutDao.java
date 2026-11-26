package com.gymlog.dao;

import com.gymlog.exception.DataAccessException;
import com.gymlog.model.DashboardStats;
import com.gymlog.model.Exercise;
import com.gymlog.model.LastSet;
import com.gymlog.model.LoggedSet;
import com.gymlog.model.Muscle;
import com.gymlog.model.Workout;
import com.gymlog.model.WorkoutSet;
import com.gymlog.model.WorkoutStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JdbcWorkoutDao implements WorkoutDao {
    /** Workout columns plus a set count and volume added up from workout_set. */
    private static final String SUMMARY_SELECT =
            "SELECT w.id, w.workout_date, w.status, w.name, w.routine_id, w.started_at, w.finished_at, "
            + "COUNT(s.id) AS set_count, COALESCE(SUM(s.reps * s.weight_kg), 0) AS volume "
            + "FROM workout w LEFT JOIN workout_set s ON s.workout_id = w.id ";
    private static final String SUMMARY_GROUP =
            " GROUP BY w.id, w.workout_date, w.status, w.name, w.routine_id, w.started_at, w.finished_at";

    /** Set columns plus the exercise they belong to. */
    private static final String SET_SELECT =
            "SELECT s.id, s.workout_id, s.reps, s.weight_kg, "
            + "e.id AS exercise_id, e.name, e.equipment, e.level, e.category, e.active, "
            + "m.id AS muscle_id, m.name AS muscle, g.name AS muscle_group "
            + "FROM workout_set s JOIN exercise e ON e.id = s.exercise_id "
            + "JOIN muscle m ON m.id = e.muscle_id JOIN muscle_group g ON g.id = m.muscle_group_id ";

    @Override
    public int insert(LocalDateTime startedAt, String name, Integer routineId) {
        String sql = "INSERT INTO workout (workout_date, status, name, routine_id, started_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(startedAt.toLocalDate()));
            ps.setString(2, WorkoutStatus.IN_PROGRESS.name());
            ps.setString(3, name);
            ps.setObject(4, routineId);                     // null for an empty workout
            ps.setTimestamp(5, Timestamp.valueOf(startedAt));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not start the workout", e);
        }
    }

    @Override
    public Workout findById(int id) {
        String sql = SUMMARY_SELECT + "WHERE w.id = ?" + SUMMARY_GROUP;
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            List<Workout> rows = readWorkouts(ps);
            return rows.isEmpty() ? null : rows.get(0);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the workout", e);
        }
    }

    @Override
    public Workout findInProgress() {
        String sql = SUMMARY_SELECT + "WHERE w.status = ?" + SUMMARY_GROUP + " ORDER BY w.id LIMIT 1";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, WorkoutStatus.IN_PROGRESS.name());
            List<Workout> rows = readWorkouts(ps);
            return rows.isEmpty() ? null : rows.get(0);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the current workout", e);
        }
    }

    @Override
    public List<Workout> findAll() {
        String sql = SUMMARY_SELECT + SUMMARY_GROUP + " ORDER BY w.workout_date DESC, w.id DESC";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return readWorkouts(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the workouts", e);
        }
    }

    @Override
    public List<Workout> findByDate(LocalDate from, LocalDate to) {
        String sql = SUMMARY_SELECT + "WHERE w.workout_date BETWEEN ? AND ?" + SUMMARY_GROUP
                + " ORDER BY w.workout_date DESC, w.id DESC";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            return readWorkouts(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the workouts", e);
        }
    }

    @Override
    public List<WorkoutSet> findSets(int workoutId) {
        String sql = SET_SELECT + "WHERE s.workout_id = ? ORDER BY s.id";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, workoutId);
            return readSets(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the sets", e);
        }
    }

    @Override
    public int insertSet(int workoutId, int exerciseId, int reps, BigDecimal weightKg) {
        String sql = "INSERT INTO workout_set (workout_id, exercise_id, reps, weight_kg) VALUES (?, ?, ?, ?)";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, workoutId);
            ps.setInt(2, exerciseId);
            ps.setInt(3, reps);
            ps.setBigDecimal(4, weightKg);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the set", e);
        }
    }

    @Override
    public boolean updateSet(int workoutId, int setId, int reps, BigDecimal weightKg) {
        // "AND workout_id = ?" makes sure the set really belongs to this workout
        String sql = "UPDATE workout_set SET reps = ?, weight_kg = ? WHERE id = ? AND workout_id = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, reps);
            ps.setBigDecimal(2, weightKg);
            ps.setInt(3, setId);
            ps.setInt(4, workoutId);
            // MySQL Connector/J counts the rows the WHERE matched, so saving the same values still returns 1.
            // 0 means no such set in this workout.
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the set", e);
        }
    }

    @Override
    public LastSet findLastCompletedSet(int exerciseId) {
        // newest workout date first; within the same day, the set logged last (highest id) first
        String sql = "SELECT s.reps, s.weight_kg, w.workout_date "
                + "FROM workout_set s JOIN workout w ON w.id = s.workout_id "
                + "WHERE s.exercise_id = ? AND w.status = ? "
                + "ORDER BY w.workout_date DESC, s.id DESC LIMIT 1";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, exerciseId);
            ps.setString(2, WorkoutStatus.COMPLETED.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;                            // this exercise was never done in a completed workout
                }
                return new LastSet(rs.getInt("reps"), rs.getBigDecimal("weight_kg"),
                        rs.getDate("workout_date").toLocalDate());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the last set", e);
        }
    }

    @Override
    public boolean deleteSet(int workoutId, int setId) {
        String sql = "DELETE FROM workout_set WHERE id = ? AND workout_id = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, setId);
            ps.setInt(2, workoutId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not remove the set", e);
        }
    }

    @Override
    public boolean finish(int id, LocalDateTime finishedAt) {
        String sql = "UPDATE workout SET status = ?, finished_at = ? WHERE id = ? AND status = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, WorkoutStatus.COMPLETED.name());
            ps.setTimestamp(2, Timestamp.valueOf(finishedAt));
            ps.setInt(3, id);
            ps.setString(4, WorkoutStatus.IN_PROGRESS.name());   // a second finish matches no row
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not finish the workout", e);
        }
    }

    @Override
    public List<Integer> findExerciseIds(int workoutId) {
        String sql = "SELECT exercise_id FROM workout_exercise WHERE workout_id = ? ORDER BY position, id";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, workoutId);
            List<Integer> ids = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("exercise_id"));
                }
            }
            return ids;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the workout's exercises", e);
        }
    }

    @Override
    public boolean addExercise(int workoutId, int exerciseId) {
        // INSERT IGNORE: the UNIQUE (workout_id, exercise_id) key turns a second add into "0 rows"
        String sql = "INSERT IGNORE INTO workout_exercise (workout_id, exercise_id, position) "
                + "SELECT ?, ?, COALESCE(MAX(position), 0) + 1 FROM workout_exercise WHERE workout_id = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, workoutId);
            ps.setInt(2, exerciseId);
            ps.setInt(3, workoutId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not add the exercise", e);
        }
    }

    @Override
    public boolean removeExercise(int workoutId, int exerciseId) {
        try (Connection con = DbConnection.getConnection()) {
            con.setAutoCommit(false);                       // its sets and the card go together
            try (PreparedStatement sets = con.prepareStatement(
                         "DELETE FROM workout_set WHERE workout_id = ? AND exercise_id = ?");
                 PreparedStatement card = con.prepareStatement(
                         "DELETE FROM workout_exercise WHERE workout_id = ? AND exercise_id = ?")) {
                sets.setInt(1, workoutId);
                sets.setInt(2, exerciseId);
                sets.executeUpdate();
                card.setInt(1, workoutId);
                card.setInt(2, exerciseId);
                boolean found = card.executeUpdate() > 0;
                con.commit();
                return found;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not remove the exercise", e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection con = DbConnection.getConnection()) {
            con.setAutoCommit(false);                       // start the transaction
            try (PreparedStatement sets = con.prepareStatement("DELETE FROM workout_set WHERE workout_id = ?");
                 PreparedStatement cards = con.prepareStatement("DELETE FROM workout_exercise WHERE workout_id = ?");
                 PreparedStatement workout = con.prepareStatement("DELETE FROM workout WHERE id = ?")) {
                sets.setInt(1, id);
                sets.executeUpdate();                       // sets and cards first, because of the foreign keys
                cards.setInt(1, id);
                cards.executeUpdate();
                workout.setInt(1, id);
                boolean found = workout.executeUpdate() > 0;
                con.commit();                               // all three deletes saved together
                return found;
            } catch (SQLException e) {
                con.rollback();                             // or neither is saved
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not discard the workout", e);
        }
    }

    @Override
    public List<WorkoutSet> findCompletedSets(LocalDate from, LocalDate to) {
        String sql = SET_SELECT + "JOIN workout w ON w.id = s.workout_id "
                + "WHERE w.status = ? AND w.workout_date BETWEEN ? AND ? ORDER BY s.id";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, WorkoutStatus.COMPLETED.name());
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            return readSets(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the report data", e);
        }
    }

    @Override
    public List<LoggedSet> findCompletedLoggedSets() {
        String sql = SET_SELECT + "JOIN workout w ON w.id = s.workout_id WHERE w.status = ? ORDER BY w.workout_date, s.id";
        String withDate = sql.replaceFirst("SELECT ", "SELECT w.workout_date, ");
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(withDate)) {
            ps.setString(1, WorkoutStatus.COMPLETED.name());
            List<LoggedSet> sets = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sets.add(new LoggedSet(readExercise(rs), rs.getInt("reps"), rs.getBigDecimal("weight_kg"),
                            rs.getDate("workout_date").toLocalDate()));
                }
            }
            return sets;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the records", e);
        }
    }

    @Override
    public DashboardStats findCompletedTotals() {
        // LEFT JOIN keeps workouts even if they have no sets. With no GROUP BY, this always returns one row.
        String sql = "SELECT COUNT(DISTINCT w.id) AS workouts, COUNT(s.id) AS sets, "
                + "COALESCE(SUM(s.reps), 0) AS reps, COALESCE(SUM(s.reps * s.weight_kg), 0) AS kg "
                + "FROM workout w LEFT JOIN workout_set s ON s.workout_id = w.id "
                + "WHERE w.status = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, WorkoutStatus.COMPLETED.name());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new DashboardStats(rs.getInt("workouts"), rs.getInt("sets"),
                        rs.getInt("reps"), rs.getBigDecimal("kg"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the dashboard totals", e);
        }
    }

    @Override
    public Map<LocalDate, Integer> countCompletedPerDay(LocalDate from, LocalDate to) {
        String sql = "SELECT workout_date, COUNT(*) AS workouts FROM workout "
                + "WHERE status = ? AND workout_date BETWEEN ? AND ? GROUP BY workout_date";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, WorkoutStatus.COMPLETED.name());
            ps.setDate(2, Date.valueOf(from));
            ps.setDate(3, Date.valueOf(to));
            Map<LocalDate, Integer> perDay = new HashMap<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    perDay.put(rs.getDate("workout_date").toLocalDate(), rs.getInt("workouts"));
                }
            }
            return perDay;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the workout calendar", e);
        }
    }

    private static List<Workout> readWorkouts(PreparedStatement ps) throws SQLException {
        List<Workout> workouts = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp started = rs.getTimestamp("started_at");
                Timestamp finished = rs.getTimestamp("finished_at");
                workouts.add(new Workout(rs.getInt("id"), rs.getDate("workout_date").toLocalDate(),
                        WorkoutStatus.valueOf(rs.getString("status")),
                        rs.getInt("set_count"), rs.getBigDecimal("volume"),
                        rs.getString("name"), (Integer) rs.getObject("routine_id", Integer.class),
                        started == null ? null : started.toLocalDateTime(),
                        finished == null ? null : finished.toLocalDateTime()));
            }
        }
        return workouts;
    }

    /** The exercise columns of SET_SELECT. Instructions are not needed for a set list, so they stay null. */
    private static Exercise readExercise(ResultSet rs) throws SQLException {
        Muscle muscle = new Muscle(rs.getInt("muscle_id"), rs.getString("muscle"), rs.getString("muscle_group"));
        return new Exercise(rs.getInt("exercise_id"), rs.getString("name"), muscle, rs.getString("equipment"),
                rs.getString("level"), rs.getString("category"), null, rs.getBoolean("active"));
    }

    private static List<WorkoutSet> readSets(PreparedStatement ps) throws SQLException {
        List<WorkoutSet> sets = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sets.add(new WorkoutSet(rs.getInt("id"), rs.getInt("workout_id"), readExercise(rs),
                        rs.getInt("reps"), rs.getBigDecimal("weight_kg")));
            }
        }
        return sets;
    }
}
