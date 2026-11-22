package com.gymlog.dao;

import com.gymlog.exception.DataAccessException;
import com.gymlog.model.Exercise;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcExerciseDao implements ExerciseDao {
    private static final String COLUMNS = "id, name, muscle_group, active";

    @Override
    public List<Exercise> findAll() {
        return search("", "");
    }

    @Override
    public List<Exercise> search(String keyword, String muscleGroup) {
        String sql = "SELECT " + COLUMNS + " FROM exercise "
                + "WHERE name LIKE ? AND (? = '' OR muscle_group = ?) ORDER BY muscle_group, name";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, muscleGroup);
            ps.setString(3, muscleGroup);
            return readAll(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Could not search the exercises", e);
        }
    }

    @Override
    public Exercise findById(int id) {
        String sql = "SELECT " + COLUMNS + " FROM exercise WHERE id = ?";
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
        String sql = "SELECT " + COLUMNS + " FROM exercise WHERE name = ?";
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
    public int insert(Exercise exercise) {
        String sql = "INSERT INTO exercise (name, muscle_group, active) VALUES (?, ?, ?)";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, exercise.getName());
            ps.setString(2, exercise.getMuscleGroup());
            ps.setBoolean(3, exercise.isActive());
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
        String sql = "UPDATE exercise SET name = ?, muscle_group = ?, active = ? WHERE id = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, exercise.getName());
            ps.setString(2, exercise.getMuscleGroup());
            ps.setBoolean(3, exercise.isActive());
            ps.setInt(4, exercise.getId());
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

    private static List<Exercise> readAll(PreparedStatement ps) throws SQLException {
        List<Exercise> exercises = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                exercises.add(new Exercise(rs.getInt("id"), rs.getString("name"),
                        rs.getString("muscle_group"), rs.getBoolean("active")));
            }
        }
        return exercises;
    }
}
