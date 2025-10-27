package backend.events;

/**
 * Interface for event listeners in the synchronization system
 */
public interface EventListener {

    /**
     * Called when an event is fired
     * 
     * @param eventType The type of event
     * @param data      Additional data associated with the event (can be null)
     */
    void onEvent(EventManager.EventType eventType, Object data);
}