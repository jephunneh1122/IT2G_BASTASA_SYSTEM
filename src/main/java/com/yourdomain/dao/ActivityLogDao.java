package com.yourdomain.dao;

import com.yourdomain.model.ActivityLog;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * All SQL for the activity_logs table (system-wide audit trail).
 */
public class ActivityLogDao {

    private static final String SQL_INSERT =
            "INSERT INTO activity_logs (user_id, action_type, description, timestamp) "
                    + "VALUES (?, ?, ?, datetime('now', 'localtime'))";
    private static final String SQL_ALL =
            "SELECT * FROM activity_logs ORDER BY timestamp DESC, id DESC";
    private static final String SQL_BY_USER =
            "SELECT * FROM activity_logs WHERE user_id = ? ORDER BY timestamp DESC, id DESC";
    private static final String SQL_CLEAR =
            "DELETE FROM activity_logs";

    /** Records one action. userId 0 means "no logged-in user" (for example a failed login). */
    public void logAction(int userId, String actionType, String description) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, userId);
            ps.setString(2, actionType);
            ps.setString(3, description);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Log error: " + e.getMessage());
        }
    }

    /** Every log entry, newest first. */
    public List<ActivityLog> getAllLogs() {
        List<ActivityLog> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.out.println("Load error: " + e.getMessage());
        }
        return list;
    }

    /** Log entries of one user, newest first. */
    public List<ActivityLog> getLogsByUserId(int userId) {
        List<ActivityLog> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_USER)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Load error: " + e.getMessage());
        }
        return list;
    }

    /** Deletes all log entries. Returns how many rows were removed (-1 on error). */
    public int clearAllLogs() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_CLEAR)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Clear error: " + e.getMessage());
            return -1;
        }
    }

    private ActivityLog mapRow(ResultSet rs) throws SQLException {
        return new ActivityLog(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("action_type"),
                rs.getString("description"),
                rs.getString("timestamp"));
    }
}
