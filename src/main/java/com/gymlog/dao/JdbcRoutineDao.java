package com.gymlog.dao;

import com.gymlog.exception.DataAccessException;
import com.gymlog.model.Routine;
import com.gymlog.model.RoutineItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcRoutineDao implements RoutineDao {
    /** A routine's items with the full exercise (same column names as JdbcExerciseDao.read expects). */
    private static final String ITEMS_SELECT =
            "SELECT ri.target_sets, ri.target_reps, e.id, e.name, e.equipment, e.level, e.category, "
            + "e.instructions, e.active, m.id AS muscle_id, m.name AS muscle, g.name AS muscle_group "
            + "FROM routine_exercise ri JOIN exercise e ON e.id = ri.exercise_id "
            + "JOIN muscle m ON m.id = e.muscle_id JOIN muscle_group g ON g.id = m.muscle_group_id "
            + "WHERE ri.routine_id = ? ORDER BY ri.position";

    @Override
    public List<Routine> findAll() {
        return findWhere("1 = 1 ORDER BY name", null);
    }

    @Override
    public Routine findById(int id) {
        List<Routine> rows = findWhere("id = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public Routine findByName(String name) {
        List<Routine> rows = findWhere("name = ?", name);      // the column's collation ignores case
        return rows.isEmpty() ? null : rows.get(0);
    }

    @Override
    public int insert(String name) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO routine (name) VALUES (?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create the routine", e);
        }
    }

    @Override
    public boolean rename(int id, String name) {
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE routine SET name = ? WHERE id = ?")) {
            ps.setString(1, name);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not rename the routine", e);
        }
    }

    @Override
    public boolean delete(int id) {
        // routine_exercise rows go with it (ON DELETE CASCADE); workouts keep their name (routine_id SET NULL)
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM routine WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete the routine", e);
        }
    }

    @Override
    public void saveItems(int routineId, List<RoutineItem> items) {
        try (Connection con = DbConnection.getConnection()) {
            con.setAutoCommit(false);                       // the old list goes and the new one comes together
            try (PreparedStatement clear = con.prepareStatement("DELETE FROM routine_exercise WHERE routine_id = ?");
                 PreparedStatement add = con.prepareStatement("INSERT INTO routine_exercise "
                         + "(routine_id, exercise_id, position, target_sets, target_reps) VALUES (?, ?, ?, ?, ?)")) {
                clear.setInt(1, routineId);
                clear.executeUpdate();
                for (int i = 0; i < items.size(); i++) {
                    RoutineItem item = items.get(i);
                    add.setInt(1, routineId);
                    add.setInt(2, item.exercise().getId());
                    add.setInt(3, i + 1);
                    add.setInt(4, item.targetSets());
                    add.setInt(5, item.targetReps());
                    add.addBatch();
                }
                add.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save the routine", e);
        }
    }

    private List<Routine> findWhere(String where, Object value) {
        String sql = "SELECT id, name FROM routine WHERE " + where;   // where is one of the fixed strings above
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (value != null) {
                ps.setObject(1, value);
            }
            List<Integer> ids = new ArrayList<>();
            List<String> names = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("id"));
                    names.add(rs.getString("name"));
                }
            }
            List<Routine> routines = new ArrayList<>();
            for (int i = 0; i < ids.size(); i++) {
                routines.add(new Routine(ids.get(i), names.get(i), findItems(con, ids.get(i))));
            }
            return routines;
        } catch (SQLException e) {
            throw new DataAccessException("Could not read the routines", e);
        }
    }

    private static List<RoutineItem> findItems(Connection con, int routineId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(ITEMS_SELECT)) {
            ps.setInt(1, routineId);
            List<RoutineItem> items = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new RoutineItem(JdbcExerciseDao.read(rs), rs.getInt("target_sets"),
                            rs.getInt("target_reps")));
                }
            }
            return items;
        }
    }
}
