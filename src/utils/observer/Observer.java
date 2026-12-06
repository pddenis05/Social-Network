package utils.observer;

/**
 * Observer interface notified whenever an observed event occurs.
 * @param <E> the event type
 */
public interface Observer<E extends Event> {
    void update(E event);
}