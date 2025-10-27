package backend;

import backend.db.DBConnection;
import backend.services.SynchronizationService;
import backend.models.Bike;
import java.sql.*;

/**
 * Script to update bikes to Indian market scooters
 */
public class UpdateBikesToScooters {

    public static void main(String[] args) {
        System.out.println("🛵 Updating bikes to Indian market scooters...");

        // Clear existing bikes and add Indian scooters
        clearExistingBikes();
        addIndianScooters();

        System.out.println("✅ Update completed! Indian scooters are now available in RENTAMOTO.");
    }

    private static void clearExistingBikes() {
        String deleteQuery = "DELETE FROM bikes";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement()) {

            int deleted = stmt.executeUpdate(deleteQuery);
            System.out.println("🗑️ Cleared " + deleted + " existing bikes");

        } catch (SQLException e) {
            System.err.println("Error clearing bikes: " + e.getMessage());
        }
    }

    private static void addIndianScooters() {
        SynchronizationService syncService = SynchronizationService.getInstance();

        // Popular Indian market scooters
        Bike[] scooters = {
                new Bike("Honda Activa 6G", 12.00, true, "good"),
                new Bike("Honda Activa 125", 14.00, true, "good"),
                new Bike("Yamaha Fascino 125", 13.50, true, "good"),
                new Bike("Yamaha Fascino 125 Fi", 15.00, true, "good"),
                new Bike("TVS Jupiter Classic", 11.50, true, "good"),
                new Bike("TVS Jupiter 125", 13.00, true, "good"),
                new Bike("Honda Dio", 10.50, true, "good"),
                new Bike("Suzuki Access 125", 12.50, true, "good"),
                new Bike("Hero Pleasure Plus", 10.00, true, "good"),
                new Bike("Bajaj Chetak Electric", 18.00, true, "good"),
                new Bike("TVS NTorq 125", 14.50, true, "good"),
                new Bike("Aprilia SR 125", 16.00, true, "good")
        };

        int addedCount = 0;
        for (Bike scooter : scooters) {
            boolean success = syncService.addBike(scooter);
            if (success) {
                addedCount++;
                System.out.println("✅ Added: " + scooter.getModel() + " - ₹" + scooter.getRatePerHour() + "/hour");
            } else {
                System.err.println("❌ Failed to add: " + scooter.getModel());
            }
        }

        System.out.println("\n🛵 Total Indian scooters added: " + addedCount);
    }
}