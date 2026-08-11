import java.time.Instant;

/**
 * How an event becomes a string. One method, so implementations can be lambdas.
 *
 * <p>Format is a property of the <em>destination</em>, not of the logger: the console wants
 * something a human can scan, the file wants something a machine can parse.
 */
@FunctionalInterface
public interface LogFormatter {

    String format(LogEvent event);

    /** Human-readable: timestamp, level, thread, logger, message. */
    static LogFormatter plain() {
        return event -> String.format("%s %-5s [%s] %s - %s",
                Instant.ofEpochMilli(event.epochMillis()),
                event.level(),
                event.threadName(),
                event.logger(),
                event.message());
    }

    /** Machine-readable: one JSON object per line, which is what a log shipper wants. */
    static LogFormatter json() {
        return event -> "{\"ts\":\"" + Instant.ofEpochMilli(event.epochMillis())
                + "\",\"level\":\"" + event.level()
                + "\",\"thread\":\"" + event.threadName()
                + "\",\"logger\":\"" + event.logger()
                + "\",\"msg\":\"" + event.message() + "\"}";
    }
}
