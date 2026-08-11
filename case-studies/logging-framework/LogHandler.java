/**
 * Chain of Responsibility — the <b>pipeline</b> variant, the one servlet filters use.
 *
 * <p>Every handler sees every event. A handler decides only whether <em>it</em> acts; it never
 * decides whether the event continues. That single line — the unconditional forward — is the
 * difference between this and the broken {@link NaiveLevelHandler}.
 */
public abstract class LogHandler {

    private LogHandler next;

    /** Returns the argument so links can be chained fluently. */
    public LogHandler setNext(LogHandler next) {
        this.next = next;
        return next;
    }

    /** Template method: the traversal is fixed here so no subclass can forget to forward. */
    public final void handle(LogEvent event) {
        if (accepts(event)) {
            write(event);
        }
        if (next != null) {
            next.handle(event);      // ALWAYS. Not in an else.
        }
    }

    public final void closeChain() {
        closeOwnAppenders();
        if (next != null) {
            next.closeChain();
        }
    }

    protected abstract boolean accepts(LogEvent event);

    protected abstract void write(LogEvent event);

    protected abstract void closeOwnAppenders();

    public abstract String label();
}
