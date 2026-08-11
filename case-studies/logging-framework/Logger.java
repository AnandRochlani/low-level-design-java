/**
 * The only class application code ever touches.
 *
 * <p>Four one-line methods over one private one. Note the order inside {@link #log}: the level
 * check happens <em>before</em> the event is built, so a disabled DEBUG call allocates nothing
 * and touches no chain. On a hot path that difference is the whole performance story.
 */
public final class Logger {

    private final String name;

    private Logger(String name) {
        this.name = name;
    }

    public static Logger of(String name) {
        return new Logger(name);
    }

    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warn(String message) {
        log(LogLevel.WARN, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    private void log(LogLevel level, String message) {
        LoggerConfig config = LoggerConfig.get();
        if (!level.atLeast(config.rootLevel())) {
            return;                                   // cheapest possible no-op
        }
        LogHandler chain = config.chain();
        if (chain == null) {
            return;
        }
        chain.handle(new LogEvent(
                config.clock().getAsLong(),
                Thread.currentThread().getName(),
                level,
                name,
                message));
    }
}
