package backend.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralized event system for real-time synchronization across the application
 */
public class EventManager {

    public enum EventType {
        BIKE_ADDED,
        BIKE_UPDATED,
        BIKE_DELETED,
        BIKE_AVAILABILITY_CHANGED,
        RENTAL_CREATED,
        RENTAL_COMPLETED,
        USER_REGISTERED,
        USER_UPDATED,
        SYSTEM_INITIALIZED
    }

    private static EventManager instance;
    private Map<EventType, List<EventListener>> listeners;

    private EventManager() {
        listeners = new HashMap<>();
        for (EventType type : EventType.values()) {
            listeners.put(type, new ArrayList<>());
        }
    }

    public static synchronized EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    public void addListener(EventType eventType, EventListener listener) {
        listeners.get(eventType).add(listener);
    }

    public void removeListener(EventType eventType, EventListener listener) {
        listeners.get(eventType).remove(listener);
    }

    public void fireEvent(EventType eventType, Object data) {
        System.out.println("🔥 Event fired: " + eventType + " with data: " + data);
        List<EventListener> eventListeners = listeners.get(eventType);
        for (EventListener listener : eventListeners) {
            try {
                listener.onEvent(eventType, data);
            } catch (Exception e) {
                System.err.println("Error notifying listener: " + e.getMessage());
            }
        }
    }

    public void fireEvent(EventType eventType) {
        fireEvent(eventType, null);
    }
}