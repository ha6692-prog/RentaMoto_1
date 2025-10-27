package backend;

import backend.db.DBConnection;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Test database connection and display data
 */
public class TestConnection {

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("  DATABASE CONNECTION TEST");
        System.out.println("===========================================\n");

        try {
            // Test connection
            Connection conn = DBConnection.getConnection();

            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Database Connection: SUCCESS");
                System.out.println("   Connected to: " + conn.getCatalog());
                System.out.println("   URL: " + conn.getMetaData().getURL());
                System.out.println();

                // Query users table
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
                if (rs.next()) {
                    System.out.println("📊 Total Users: " + rs.getInt("count"));
                }

                // Query bikes table
                rs = stmt.executeQuery("SELECT COUNT(*) as count FROM bikes");
                if (rs.next()) {
                    System.out.println("🚲 Total Bikes: " + rs.getInt("count"));
                }

                // Query rentals table
                rs = stmt.executeQuery("SELECT COUNT(*) as count FROM rentals");
                if (rs.next()) {
                    System.out.println("🎫 Total Rentals: " + rs.getInt("count"));
                }

                System.out.println();

                // Show sample users
                System.out.println("Sample Users:");
                rs = stmt.executeQuery("SELECT username, name, role FROM users LIMIT 5");
                while (rs.next()) {
                    System.out.println("  - " + rs.getString("username") +
                            " (" + rs.getString("name") + ") - " +
                            rs.getString("role").toUpperCase());
                }

                System.out.println();

                // Show sample bikes
                System.out.println("Sample Available Bikes:");
                rs = stmt.executeQuery(
                        "SELECT model, rate_per_hour, available FROM bikes WHERE available = true LIMIT 5");
                while (rs.next()) {
                    System.out.println("  - " + rs.getString("model") +
                            " (₹" + rs.getDouble("rate_per_hour") + "/hour)");
                }

                System.out.println();
                System.out.println("===========================================");
                System.out.println("✅ ALL DATABASE TESTS PASSED!");
                System.out.println("===========================================");

                rs.close();
                stmt.close();

            } else {
                System.out.println("❌ Database Connection: FAILED");
            }

        } catch (Exception e) {
            System.out.println("❌ ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
