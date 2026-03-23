package backend;

import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Data Access Object for User operations.
 * Handles signup, login, and user management.
 */
public class UserDAO {

    /**
     * Hash password using SHA-256.
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    /**
     * Register a new user (Signup).
     * Returns true if successful, false if username/email already exists.
     */
    public static boolean signup(String username, String password, String fullName, String email, String role) {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, role) VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, role != null ? role : "OFFICER");
            ps.executeUpdate();
            ps.close();
            System.out.println("[AUTH] User registered: " + username);
            return true;
        } catch (SQLException e) {
            System.err.println("[AUTH] Signup failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Authenticate a user (Login).
     * Returns User object if credentials match, null otherwise.
     */
    public static User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(rs.getString("created_at"));
                rs.close();
                ps.close();
                System.out.println("[AUTH] Login successful: " + username);
                return user;
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("[AUTH] Login error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Check if username already exists.
     */
    public static boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            rs.next();
            boolean exists = rs.getInt(1) > 0;
            rs.close();
            ps.close();
            return exists;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Check if email already exists.
     */
    public static boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            rs.next();
            boolean exists = rs.getInt(1) > 0;
            rs.close();
            ps.close();
            return exists;
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Get total user count.
     */
    public static int getUserCount() {
        String sql = "SELECT COUNT(*) FROM users";
        try {
            Connection conn = DatabaseConnection.getConnection();
            Statement s = conn.createStatement();
            ResultSet rs = s.executeQuery(sql);
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            s.close();
            return count;
        } catch (SQLException e) {
            return 0;
        }
    }
}
