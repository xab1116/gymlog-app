package com.gymlog.dao;

import com.gymlog.exception.DataAccessException;
import com.gymlog.model.Exercise;
import com.gymlog.model.Muscle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcExerciseDao implements ExerciseDao {
    /** Exercise columns plus the name of its muscle and of that muscle's group. */
    private static final String SELECT =
            "SELECT e.id, e.name, e.equipment, e.level, e.category, e.instructions, e.active, "
            + "m.id AS muscle_id, m.name AS muscle, g.name AS muscle_group "
            + "FROM exercise e JOIN muscle m ON m.id = e.muscle_id "
            + "JOIN muscle_group g ON g.id = m.muscle_group_id ";

    @Override
    public List<Exercise> findAll() {
        return search("", "", "");
    }

    @Override
    public List<Exercise> search(String keyword, String muscleGroup, String muscle) {
        String sql = SELECT + "WHERE e.name LIKE ? AND (? = '' OR g.name = ?) AND (? = '' OR m.name = ?) "
                + "ORDER BY g.id, m.id, e.name";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            // % and _ are wildcards in LIKE; escape them so "%" searches for a real percent sign
            String literal = keyword.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
            ps.setString(1, "%" + literal + "%");
            ps.setString(2, muscleGroup);
            ps.setString(3, muscleGroup);
            ps.setString(4, muscle);
            ps.setString(5, muscle);
            return readAll(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not search the exercises", e);
        }
    }

    @Override
    public Exercise findById(int id) {
        String sql = SELECT + "WHERE e.id = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            List<Exercise> rows = readAll(ps);
            return rows.isEmpty() ? null : rows.get(0);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the exercise", e);
        }
    }

    @Override
    public Exercise findByName(String name) {
        String sql = SELECT + "WHERE e.name = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            List<Exercise> rows = readAll(ps);
            return rows.isEmpty() ? null : rows.get(0);
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the exercise", e);
        }
    }

    @Override
    public List<Muscle> findMuscles() {
        String sql = "SELECT m.id, m.name, g.name AS muscle_group FROM muscle m "
                + "JOIN muscle_group g ON g.id = m.muscle_group_id ORDER BY g.id, m.id";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Muscle> muscles = new ArrayList<>();
            while (rs.next()) {
                muscles.add(new Muscle(rs.getInt("id"), rs.getString("name"), rs.getString("muscle_group")));
            }
            return muscles;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the muscles", e);
        }
    }

    @Override
    public int insert(Exercise exercise) {
        String sql = "INSERT INTO exercise (name, muscle_id, equipment, level, category, instructions, active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setFields(ps, exercise);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not add the exercise", e);
        }
    }

    @Override
    public boolean update(Exercise exercise) {
        String sql = "UPDATE exercise SET name = ?, muscle_id = ?, equipment = ?, level = ?, category = ?, "
                + "instructions = ?, active = ? WHERE id = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setFields(ps, exercise);
            ps.setInt(8, exercise.getId());
            return ps.executeUpdate() > 0;      // 0 rows affected means "not found"
        } catch (SQLException e) {
            throw new DataAccessException("Could not update the exercise", e);
        }
    }
    @Override
    public boolean delete(int id) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM exercise WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the exercise", e);
        }
    }

    @Override
    public boolean isUsedInSets(int id) {
        String sql = "SELECT 1 FROM workout_set WHERE exercise_id = ? LIMIT 1";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check the exercise", e);
        }
    }

    /** Parameters 1 to 7, in the same order in INSERT and UPDATE. setString(null) stores NULL. */
    private static void setFields(PreparedStatement ps, Exercise exercise) throws SQLException {
        ps.setString(1, exercise.getName());
        ps.setInt(2, exercise.getMuscleId());
        ps.setString(3, exercise.getEquipment());
        ps.setString(4, exercise.getLevel());
        ps.setString(5, exercise.getCategory());
        ps.setString(6, exercise.getInstructions());
        ps.setBoolean(7, exercise.isActive());
    }

    private static List<Exercise> readAll(PreparedStatement ps) throws SQLException {
        List<Exercise> exercises = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                exercises.add(read(rs));
            }
        }
        return exercises;
    }

    /** One row of SELECT as an Exercise. JdbcRoutineDao reads its items with the same column names. */
    static Exercise read(ResultSet rs) throws SQLException {
        Muscle muscle = new Muscle(rs.getInt("muscle_id"), rs.getString("muscle"), rs.getString("muscle_group"));
        return new Exercise(rs.getInt("id"), rs.getString("name"), muscle, rs.getString("equipment"),
                rs.getString("level"), rs.getString("category"), rs.getString("instructions"),
                rs.getBoolean("active"));
    }
}
