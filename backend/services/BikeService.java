package backend.services;

import backend.db.DBConnection;
import backend.models.Bike;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class for Bike-related database operations
 * Note: For synchronized operations, use SynchronizationService instead
 */
public class BikeService {

    /**
     * Add a new bike to inventory
     * 
     * @param bike Bike object to add
     * @return true if addition successful
     */
    public boolean addBike(Bike bike) {
        String query = "INSERT INTO bikes (model, rate_per_hour, available, maintenance_status) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, bike.getModel());
            stmt.setDouble(2, bike.getRatePerHour());
            stmt.setBoolean(3, bike.isAvailable());
            stmt.setString(4, bike.getMaintenanceStatus());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error adding bike: " + e.getMessage());
            return false;
        }
    }

    /**
     * Update bike information
     * 
     * @param bike Bike object with updated information
     * @return true if update successful
     */
    public boolean updateBike(Bike bike) {
        String query = "UPDATE bikes SET model = ?, rate_per_hour = ?, available = ?, maintenance_status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, bike.getModel());
            stmt.setDouble(2, bike.getRatePerHour());
            stmt.setBoolean(3, bike.isAvailable());
            stmt.setString(4, bike.getMaintenanceStatus());
            stmt.setInt(5, bike.getId());

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating bike: " + e.getMessage());
            return false;
        }
    }

    /**
     * Delete a bike from inventory
     * 
     * @param bikeId Bike ID to delete
     * @return true if deletion successful
     */
    public boolean deleteBike(int bikeId) {
        String query = "DELETE FROM bikes WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, bikeId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting bike: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get all bikes
     * 
     * @return List of all bikes
     */
    public List<Bike> getAllBikes() {
        List<Bike> bikes = new ArrayList<>();
        String query = "SELECT * FROM bikes";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Bike bike = new Bike(
                        rs.getInt("id"),
                        rs.getString("model"),
                        rs.getDouble("rate_per_hour"),
                        rs.getBoolean("available"),
                        rs.getString("maintenance_status"));
                bikes.add(bike);
            }

        } catch (SQLException e) {
            System.err.println("Error getting all bikes: " + e.getMessage());
        }

        return bikes;
    }

    /**
     * Get only available bikes
     * 
     * @return List of available bikes
     */
    public List<Bike> getAvailableBikes() {
        List<Bike> bikes = new ArrayList<>();
        String query = "SELECT * FROM bikes WHERE available = true AND maintenance_status = 'good'";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Bike bike = new Bike(
                        rs.getInt("id"),
                        rs.getString("model"),
                        rs.getDouble("rate_per_hour"),
                        rs.getBoolean("available"),
                        rs.getString("maintenance_status"));
                bikes.add(bike);
            }

        } catch (SQLException e) {
            System.err.println("Error getting available bikes: " + e.getMessage());
        }

        return bikes;
    }

    /**
     * Get bike by ID
     * 
     * @param bikeId Bike ID
     * @return Bike object
     */
    public Bike getBikeById(int bikeId) {
        String query = "SELECT * FROM bikes WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, bikeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Bike(
                        rs.getInt("id"),
                        rs.getString("model"),
                        rs.getDouble("rate_per_hour"),
                        rs.getBoolean("available"),
                        rs.getString("maintenance_status"));
            }

        } catch (SQLException e) {
            System.err.println("Error getting bike: " + e.getMessage());
        }

        return null;
    }

    /**
     * Update bike availability status
     * 
     * @param bikeId    Bike ID
     * @param available Availability status
     * @return true if update successful
     */
    public boolean updateBikeAvailability(int bikeId, boolean available) {
        String query = "UPDATE bikes SET available = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setBoolean(1, available);
            stmt.setInt(2, bikeId);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating bike availability: " + e.getMessage());
            return false;
        }
    }
}
