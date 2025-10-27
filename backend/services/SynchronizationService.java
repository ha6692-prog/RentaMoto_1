package backend.services;

import backend.events.EventManager;
import backend.events.EventListener;
import backend.models.Bike;
import backend.models.Rental;
import backend.models.User;
import backend.utils.Logger;
import java.util.List;
import java.util.Map;

/**
 * Central synchronization service that coordinates all backend operations
 * and ensures real-time updates across all components
 */
public class SynchronizationService implements EventListener {

    private static SynchronizationService instance;
    private BikeService bikeService;
    private RentalService rentalService;
    private UserService userService;
    private EventManager eventManager;

    private SynchronizationService() {
        this.bikeService = new BikeService();
        this.rentalService = new RentalService();
        this.userService = new UserService();
        this.eventManager = EventManager.getInstance();

        // Register as listener for all events
        eventManager.addListener(EventManager.EventType.BIKE_ADDED, this);
        eventManager.addListener(EventManager.EventType.BIKE_UPDATED, this);
        eventManager.addListener(EventManager.EventType.BIKE_DELETED, this);
        eventManager.addListener(EventManager.EventType.BIKE_AVAILABILITY_CHANGED, this);
        eventManager.addListener(EventManager.EventType.RENTAL_CREATED, this);
        eventManager.addListener(EventManager.EventType.RENTAL_COMPLETED, this);
        eventManager.addListener(EventManager.EventType.USER_REGISTERED, this);
        eventManager.addListener(EventManager.EventType.USER_UPDATED, this);

        Logger.info("🔄 Synchronization Service initialized and listening for events");
    }

    public static synchronized SynchronizationService getInstance() {
        if (instance == null) {
            instance = new SynchronizationService();
        }
        return instance;
    }

    // ===== BIKE OPERATIONS =====

    public boolean addBike(Bike bike) {
        boolean success = bikeService.addBike(bike);
        if (success) {
            Logger.logSynchronizationEvent("BIKE_ADDED", bike.getModel());
        }
        return success;
    }

    public boolean updateBike(Bike bike) {
        boolean success = bikeService.updateBike(bike);
        if (success) {
            Logger.logSynchronizationEvent("BIKE_UPDATED", bike.getModel());
        }
        return success;
    }

    public boolean deleteBike(int bikeId) {
        boolean success = bikeService.deleteBike(bikeId);
        if (success) {
            Logger.logSynchronizationEvent("BIKE_DELETED", "ID " + bikeId);
        }
        return success;
    }

    public boolean updateBikeAvailability(int bikeId, boolean available) {
        boolean success = bikeService.updateBikeAvailability(bikeId, available);
        if (success) {
            Bike bike = bikeService.getBikeById(bikeId);
            Logger.logSynchronizationEvent("BIKE_AVAILABILITY_CHANGED", bike.getModel() + " -> " + available);
        }
        return success;
    }

    // ===== RENTAL OPERATIONS =====

    public boolean createRental(Rental rental) {
        boolean success = rentalService.createRental(rental);
        if (success) {
            Logger.logSynchronizationEvent("RENTAL_CREATED",
                    "Bike ID " + rental.getBikeId() + " for user " + rental.getUserId());
        }
        return success;
    }

    public boolean completeRental(int rentalId) {
        boolean success = rentalService.completeRental(rentalId);
        if (success) {
            Logger.logSynchronizationEvent("RENTAL_COMPLETED", "Rental ID " + rentalId);
        }
        return success;
    }

    // ===== USER OPERATIONS =====

    public boolean registerUser(User user) {
        boolean success = userService.registerUser(user);
        if (success) {
            Logger.logSynchronizationEvent("USER_REGISTERED", user.getUsername());
        }
        return success;
    }

    public boolean updateUser(User user) {
        boolean success = userService.updateUser(user);
        if (success) {
            Logger.logSynchronizationEvent("USER_UPDATED", user.getUsername());
        }
        return success;
    }

    // ===== DATA RETRIEVAL METHODS =====

    public List<Bike> getAllBikes() {
        return bikeService.getAllBikes();
    }

    public List<Bike> getAvailableBikes() {
        return bikeService.getAvailableBikes();
    }

    public Bike getBikeById(int bikeId) {
        return bikeService.getBikeById(bikeId);
    }

    public List<Rental> getAllActiveRentals() {
        return rentalService.getAllActiveRentals();
    }

    public List<Rental> getActiveRentalsByUser(int userId) {
        return rentalService.getActiveRentalsByUser(userId);
    }

    public Rental getRentalById(int rentalId) {
        return rentalService.getRentalById(rentalId);
    }

    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    public User authenticateUser(String username, String password) {
        return userService.login(username, password);
    }

    public User getUserById(int userId) {
        return userService.getUserById(userId);
    }

    // ===== STATISTICS METHODS =====

    public int getTotalRentals() {
        return rentalService.getTotalRentalCount();
    }

    public double getTotalRevenue() {
        return rentalService.getTotalRevenue();
    }

    public Map<String, Integer> getBikePopularity() {
        return rentalService.getBikePopularity();
    }

    // ===== EVENT HANDLING =====

    @Override
    public void onEvent(EventManager.EventType eventType, Object data) {
        Logger.logSynchronizationEvent("EVENT_RECEIVED", eventType.toString());

        switch (eventType) {
            case BIKE_ADDED:
            case BIKE_UPDATED:
            case BIKE_DELETED:
            case BIKE_AVAILABILITY_CHANGED:
                Logger.info("🔄 Bike data synchronized across all components");
                break;

            case RENTAL_CREATED:
            case RENTAL_COMPLETED:
                Logger.info("🔄 Rental data synchronized across all components");
                break;

            case USER_REGISTERED:
            case USER_UPDATED:
                Logger.info("🔄 User data synchronized across all components");
                break;

            case SYSTEM_INITIALIZED:
                Logger.info("🚀 System initialization synchronized");
                break;
        }
    }

    // ===== UTILITY METHODS =====

    public void refreshAllData() {
        Logger.info("🔄 Refreshing all synchronized data...");
        // This method can be called to force refresh all cached data
        eventManager.fireEvent(EventManager.EventType.SYSTEM_INITIALIZED);
    }
}