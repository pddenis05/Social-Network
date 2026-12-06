package utils.observer;

/**
 * Observable subject interface managing subscribed observers.
 * @param <E> the event type
 */
public interface Observable<E extends Event> {
    void addObserver(Observer<E> e);
    void removeObserver(Observer<E> e);
    void notifyObservers(E t);
}