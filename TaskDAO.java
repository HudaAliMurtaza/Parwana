package com.parwana.db;

import com.parwana.db.dao.TaskDAOInterface;
import com.parwana.exception.DatabaseException;
import com.parwana.model.Task;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO implements TaskDAOInterface {

    @Override
    public boolean create(Task t) {
        String sql = "INSERT INTO tasks (task_id, task_type, description, start_date, expected_completion, status, ngo_id, area_id) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, t.getTaskID());
            ps.setString(2, t.getTaskType());
            ps.setString(3, t.getDescription());
            ps.setDate(4, t.getStartDate() != null ? Date.valueOf(t.getStartDate()) : null);
            ps.setDate(5, t.getExpectedCompletion() != null ? Date.valueOf(t.getExpectedCompletion()) : null);
            ps.setString(6, t.getStatus());
            ps.setString(7, t.getNgoID());
            ps.setString(8, t.getAreaID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create task: " + t.getTaskID(), e);
        }
    }

    @Override
    public List<Task> findAll() {
        List<Task> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM tasks ORDER BY start_date DESC")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to retrieve tasks", e);
        }
        return list;
    }

    @Override
    public List<Task> findByStatus(String status) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE status = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find tasks by status: " + status, e);
        }
        return list;
    }

    /**
     * Returns the total number of tasks — used by the service layer for ID generation.
     */
    public int getCount() {
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM tasks")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count tasks", e);
        }
        return 0;
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        Date sd = rs.getDate("start_date");
        Date ec = rs.getDate("expected_completion");
        return new Task(
            rs.getString("task_id"),
            rs.getString("task_type"),
            rs.getString("description"),
            sd != null ? sd.toLocalDate() : null,
            ec != null ? ec.toLocalDate() : null,
            rs.getString("status"),
            rs.getString("ngo_id"),
            rs.getString("area_id")
        );
    }
}
