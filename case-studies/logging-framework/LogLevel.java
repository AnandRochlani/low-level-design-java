/**
 * Levels are ordered, and that ordering is the whole filtering rule.
 *
 * <p>The severity number is what lets a handler say "anything at or above WARN" instead of
 * listing levels — which is exactly the bug the naive chain in this project makes.
 */
public enum LogLevel {

    DEBUG(10),
    INFO(20),
    WARN(30),
    ERROR(40);

    private final int severity;

    LogLevel(int severity) {
        this.severity = severity;
    }

    public int severity() {
        return severity;
    }

    /** "Is this event at least as serious as the threshold?" */
    public boolean atLeast(LogLevel threshold) {
        return this.severity >= threshold.severity;
    }
}
