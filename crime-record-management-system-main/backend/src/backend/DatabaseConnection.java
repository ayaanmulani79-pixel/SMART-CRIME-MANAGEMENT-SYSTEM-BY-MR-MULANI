package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages MySQL database connections for the CRMS application.
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/crms_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "root123";

    private static Connection connection = null;

    /**
     * Get a database connection (singleton pattern).
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found.", e);
            }
        }
        return connection;
    }

    /**
     * Initialize the database - create tables if they don't exist.
     */
    public static void initializeDatabase() {
        try {
            // First connect without database to create it
            Connection initConn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                USER, PASSWORD);
            Statement stmt = initConn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS crms_db");
            stmt.close();
            initConn.close();

            // Now connect to the database and create tables
            Connection conn = getConnection();
            Statement s = conn.createStatement();

            // Create users table
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  username VARCHAR(50) NOT NULL UNIQUE," +
                "  password_hash VARCHAR(255) NOT NULL," +
                "  full_name VARCHAR(100) NOT NULL," +
                "  email VARCHAR(100) NOT NULL UNIQUE," +
                "  role VARCHAR(20) DEFAULT 'OFFICER'," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );

            // Create crime_records table
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS crime_records (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  fir_number VARCHAR(20) NOT NULL UNIQUE," +
                "  crime_type VARCHAR(50) NOT NULL," +
                "  description TEXT," +
                "  victim_name VARCHAR(100)," +
                "  victim_contact VARCHAR(50)," +
                "  suspect_name VARCHAR(100)," +
                "  suspect_description TEXT," +
                "  location VARCHAR(200)," +
                "  crime_date DATE," +
                "  status VARCHAR(30) DEFAULT 'REGISTERED'," +
                "  severity VARCHAR(20) DEFAULT 'MEDIUM'," +
                "  officer_name VARCHAR(100)," +
                "  reported_by VARCHAR(100)," +
                "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );

            s.close();
            System.out.println("[DB] Database initialized successfully.");

        } catch (SQLException e) {
            System.err.println("[DB] Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Close the database connection.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing connection: " + e.getMessage());
        }
    }
}
