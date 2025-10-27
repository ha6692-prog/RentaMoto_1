import backend.db.DBConnection;
import java.sql.*;

public class ShowAllUsers {
    public static void main(String[] args) {
        System.out.println("=======================================================================");
        System.out.println("                    RENTAMOTO - ALL REGISTERED USERS");
        System.out.println("=======================================================================\n");

        String query = "SELECT * FROM users ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            System.out.printf("%-4s %-15s %-15s %-25s %-8s %-20s%n",
                    "ID", "USERNAME", "PASSWORD", "NAME", "ROLE", "CREATED AT");
            System.out.println("-----------------------------------------------------------------------");

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.printf("%-4d %-15s %-15s %-25s %-8s %-20s%n",
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getString("role").toUpperCase(),
                        rs.getTimestamp("created_at"));
            }

            System.out.println("-----------------------------------------------------------------------");
            System.out.println("Total Users: " + count);
            System.out.println("=======================================================================");

        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
