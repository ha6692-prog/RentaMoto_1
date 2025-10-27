package backend.services;

import backend.db.DBConnection;
import backend.models.Rental;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Service class for Rental-related database operations
 */
public class RentalService {

    private BikeService bikeService = new BikeService();

    /**
     * Create a new rental
     * 
     * @param rental Rental object
     * @return true if rental creation successful
     */
    public boolean createRental(Rental rental) {
        String query = "INSERT INTO rentals (user_id, bike_id, hours, total_cost, status, rental_date) VALUES (?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, rental.getUserId());
            stmt.setInt(2, rental.getBikeId());
            stmt.setInt(3, rental.getHours());
            stmt.setDouble(4, rental.getTotalCost());
            stmt.setString(5, rental.getStatus());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                // Update bike availability
                bikeService.updateBikeAvailability(rental.getBikeId(), false);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error creating rental: " + e.getMessage());
        }

        return false;
    }

    /**
     * Complete a rental (return bike)
     * 
     * @param rentalId Rental ID
     * @return true if completion successful
     */
    public boolean completeRental(int rentalId) {
        String query = "UPDATE rentals SET status = 'completed', return_date = NOW() WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            // Get rental to find bike ID
            Rental rental = getRentalById(rentalId);

            if (rental != null) {
                stmt.setInt(1, rentalId);
                int rowsAffected = stmt.executeUpdate();

                if (rowsAffected > 0) {
                    // Update bike availability
                    bikeService.updateBikeAvailability(rental.getBikeId(), true);
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error completing rental: " + e.getMessage());
        }

        return false;
    }

    /**
     * Get rental by ID
     * 
     * @param rentalId Rental ID
     * @return Rental object
     */
    public Rental getRentalById(int rentalId) {
        String query = "SELECT * FROM rentals WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, rentalId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Rental(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("bike_id"),
                        rs.getInt("hours"),
                        rs.getDouble("total_cost"),
                        rs.getString("status"),
                        rs.getTimestamp("rental_date"),
                        rs.getTimestamp("return_date"));
            }

        } catch (SQLException e) {
            System.err.println("Error getting rental: " + e.getMessage());
        }

        return null;
    }

    /**
     * Get all rentals
     * 
     * @return List of all rentals
     */
    public List<Rental> getAllRentals() {
        List<Rental> rentals = new ArrayList<>();
        String query = "SELECT r.*, u.name as user_name, b.model as bike_model " +
                "FROM rentals r " +
                "JOIN users u ON r.user_id = u.id " +
                "JOIN bikes b ON r.bike_id = b.id " +
                "ORDER BY r.rental_date DESC";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Rental rental = new Rental(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("bike_id"),
                        rs.getInt("hours"),
                        rs.getDouble("total_cost"),
                        rs.getString("status"),
                        rs.getTimestamp("rental_date"),
                        rs.getTimestamp("return_date"));
                rental.setUserName(rs.getString("user_name"));
                rental.setBikeModel(rs.getString("bike_model"));
                rentals.add(rental);
            }

        } catch (SQLException e) {
            System.err.println("Error getting all rentals: " + e.getMessage());
        }

        return rentals;
    }

    /**
     * Get active rentals for a user
     * 
     * @param userId User ID
     * @return List of active rentals
     */
    public List<Rental> getActiveRentalsByUser(int userId) {
        List<Rental> rentals = new ArrayList<>();
        String query = "SELECT r.*, b.model as bike_model " +
                "FROM rentals r " +
                "JOIN bikes b ON r.bike_id = b.id " +
                "WHERE r.user_id = ? AND r.status = 'active' " +
                "ORDER BY r.rental_date DESC";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Rental rental = new Rental(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("bike_id"),
                        rs.getInt("hours"),
                        rs.getDouble("total_cost"),
                        rs.getString("status"),
                        rs.getTimestamp("rental_date"),
                        rs.getTimestamp("return_date"));
                rental.setBikeModel(rs.getString("bike_model"));
                rentals.add(rental);
            }

        } catch (SQLException e) {
            System.err.println("Error getting user rentals: " + e.getMessage());
        }

        return rentals;
    }

    /**
     * Get all active rentals (for admin view)
     * 
     * @return List of all active rentals
     */
    public List<Rental> getAllActiveRentals() {
        List<Rental> rentals = new ArrayList<>();
        String query = "SELECT r.*, b.model as bike_model, u.name as user_name " +
                "FROM rentals r " +
                "JOIN bikes b ON r.bike_id = b.id " +
                "JOIN users u ON r.user_id = u.id " +
                "WHERE r.status = 'active' " +
                "ORDER BY r.rental_date DESC";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Rental rental = new Rental(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("bike_id"),
                        rs.getInt("hours"),
                        rs.getDouble("total_cost"),
                        rs.getString("status"),
                        rs.getTimestamp("rental_date"),
                        rs.getTimestamp("return_date"));
                rental.setBikeModel(rs.getString("bike_model"));
                rental.setUserName(rs.getString("user_name"));
                rentals.add(rental);
            }

        } catch (SQLException e) {
            System.err.println("Error getting all active rentals: " + e.getMessage());
        }

        return rentals;
    }

    /**
     * Get total revenue
     * 
     * @return Total revenue from all completed rentals
     */
    public double getTotalRevenue() {
        String query = "SELECT SUM(total_cost) as revenue FROM rentals WHERE status = 'completed'";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getDouble("revenue");
            }

        } catch (SQLException e) {
            System.err.println("Error getting total revenue: " + e.getMessage());
        }

        return 0.0;
    }

    /**
     * Get total number of rentals
     * 
     * @return Total rental count
     */
    public int getTotalRentalCount() {
        String query = "SELECT COUNT(*) as count FROM rentals";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.err.println("Error getting rental count: " + e.getMessage());
        }

        return 0;
    }

    /**
     * Get bike popularity statistics
     * 
     * @return Map of bike models and their rental counts
     */
    public Map<String, Integer> getBikePopularity() {
        Map<String, Integer> popularity = new HashMap<>();
        String query = "SELECT b.model, COUNT(r.id) as rental_count " +
                "FROM bikes b " +
                "LEFT JOIN rentals r ON b.id = r.bike_id " +
                "GROUP BY b.id, b.model " +
                "ORDER BY rental_count DESC";

        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                popularity.put(rs.getString("model"), rs.getInt("rental_count"));
            }

        } catch (SQLException e) {
            System.err.println("Error getting bike popularity: " + e.getMessage());
        }

        return popularity;
    }
}
