import java.util.ArrayList;
import java.util.List;

/**
 * The Observer seam, in fifteen lines.
 *
 * Listeners are held in an ArrayList and notified in subscription order, so the
 * demo output is deterministic run after run.
 */
public final class EventBus {

    /** One method. That is the entire contract for "wants to know what happened". */
    public interface Listener {
        void on(DomainEvent event);
    }

    private final List<Listener> listeners = new ArrayList<>();

    public void subscribe(Listener listener) {
        listeners.add(listener);
    }

    public void publish(DomainEvent event) {
        for (Listener listener : listeners) {
            listener.on(event);
        }
    }
}
