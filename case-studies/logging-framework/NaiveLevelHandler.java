import java.util.List;

/**
 * THE WRONG TURN — kept in the repo on purpose.
 *
 * <p>This is the version most candidates write: one handler per <em>level</em>, first match
 * wins, chain stops. It looks exactly like the support-ticket escalation example from the
 * Chain of Responsibility lesson, and for logging it is wrong twice over:
 *
 * <ol>
 *   <li>an event whose level has no handler falls off the end and vanishes silently;</li>
 *   <li>an event that matches early never reaches the destinations behind it — so your ERROR
 *       prints on the console and never lands in the audit file.</li>
 * </ol>
 *
 * <p>Escalation chains stop at the first match because only one person should answer the
 * ticket. Logging is a broadcast. Same pattern, opposite traversal rule.
 */
public final class NaiveLevelHandler {

    private final LogLevel exactly;
    private final List<Appender> appenders;
    private NaiveLevelHandler next;

    public NaiveLevelHandler(LogLevel exactly, List<Appender> appenders) {
        this.exactly = exactly;
        this.appenders = List.copyOf(appenders);
    }

    public NaiveLevelHandler setNext(NaiveLevelHandler next) {
        this.next = next;
        return next;
    }

    public void handle(LogEvent event) {
        if (event.level() == exactly) {
            for (Appender appender : appenders) {
                appender.append(event);
            }
            return;                       // <-- first match wins, and the chain stops here
        }
        if (next != null) {
            next.handle(event);
        }
        // and if there is no next, the event is simply gone. No warning, no counter.
    }

    public void closeChain() {
        for (Appender appender : appenders) {
            appender.close();
        }
        if (next != null) {
            next.closeChain();
        }
    }
}
