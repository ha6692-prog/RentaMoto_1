package backend.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection handler using JDBC
 * Manages MySQL database connections for the RENTAMOTO application
 * 
 */
public class DBConnection {

    // Database credentials - UPDATE THESE WITH YOUR MYSQL SETTINGS
    private static final String URL = "jdbc:mysql://localhost:3306/rentamoto";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    /**
     * Establishes and returns a database connection
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Create new connection each time for thread safety and to avoid closed
            // connection issues
            Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("✅ Database connected successfully!");
            return conn;

        } catch (ClassNotFoundException e) {
            System.err.println(" MySQL JDBC Driver not found!");
            System.err.println("Please add mysql-connector-java JAR to your classpath.");
            throw new SQLException("JDBC Driver not found", e);

        } catch (SQLException e) {
            System.err.println(" Database connection failed!");
            System.err.println("Error: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Tests the database connection
     * 
     * @return true if connection is successful
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                conn.close(); // Close the test connection
                return true;
            }
            return false;
        } catch (SQLException e) {
            return false;
        }
    }
}
