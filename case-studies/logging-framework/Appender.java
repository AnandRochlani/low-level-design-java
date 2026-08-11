/**
 * A destination. Console, file, socket, in-memory buffer — one method each.
 *
 * <p>Appenders never decide <em>whether</em> to log. That is the handler's job. An appender
 * that also filters is the second most common mistake in this problem.
 */
public interface Appender {

    void append(LogEvent event);

    /** Flush and release. Async appenders must drain here, not discard. */
    default void close() {
    }

    String name();
}
