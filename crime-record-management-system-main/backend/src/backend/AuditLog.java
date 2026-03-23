package backend;

import java.sql.*;

/**
 * Audit Log - Tracks all user actions in the system.
 */
public class AuditLog {

    /**
     * Initialize audit_log table.
     */
    public static void initTable() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement s = conn.createStatement();
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS audit_log (" +
                "  log_id INT AUTO_INCREMENT PRIMARY KEY," +
                "  username VARCHAR(50)," +
                "  action VARCHAR(100)," +
                "  record_info VARCHAR(200)," +
                "  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );
            s.close();
            System.out.println("[AUDIT] Audit log table ready.");
        } catch (SQLException e) {
            System.err.println("[AUDIT] Error creating audit table: " + e.getMessage());
        }
    }

    /**
     * Log an action.
     */
    public static void log(String username, String action, String recordInfo) {
        String sql = "INSERT INTO audit_log (username, action, record_info) VALUES (?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, action);
            ps.setString(3, recordInfo);
            ps.executeUpdate();
            ps.close();
            System.out.println("[AUDIT] " + username + " -> " + action + ": " + recordInfo);
        } catch (SQLException e) {
            System.err.println("[AUDIT] Error logging: " + e.getMessage());
        }
    }
}
