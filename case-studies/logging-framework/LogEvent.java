/**
 * One log line, frozen at the call site.
 *
 * <p>A record, so it is immutable — which is the only reason it is safe to hand to an
 * async appender running on another thread. Note {@code threadName}: it is captured here,
 * where the call happened, not in the appender, where it would say "log-worker" every time.
 */
public record LogEvent(
        long epochMillis,
        String threadName,
        LogLevel level,
        String logger,
        String message) {
}
