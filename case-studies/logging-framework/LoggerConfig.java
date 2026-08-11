import java.util.function.LongSupplier;

/**
 * The one legitimate Singleton in this course: global, cross-cutting, no identity of its own.
 *
 * <p>Initialization-on-demand holder idiom — the JVM's class-loading lock does the work, so
 * there is no {@code synchronized}, no {@code volatile} instance field, and no double-checked
 * locking to get subtly wrong. The mutable settings are {@code volatile} because they are read
 * on every log call from every thread and written from a config reload.
 */
public final class LoggerConfig {

    private LoggerConfig() {
    }

    private static final class Holder {
        private static final LoggerConfig INSTANCE = new LoggerConfig();
    }

    public static LoggerConfig get() {
        return Holder.INSTANCE;
    }

    private volatile LogLevel rootLevel = LogLevel.INFO;
    private volatile LogHandler chain;
    private volatile LongSupplier clock = System::currentTimeMillis;

    public LogLevel rootLevel() {
        return rootLevel;
    }

    public LoggerConfig rootLevel(LogLevel level) {
        this.rootLevel = level;
        return this;
    }

    public LogHandler chain() {
        return chain;
    }

    public LoggerConfig chain(LogHandler chain) {
        this.chain = chain;
        return this;
    }

    /** Injected for the same reason the KV store injects one: so output is reproducible. */
    public LongSupplier clock() {
        return clock;
    }

    public LoggerConfig clock(LongSupplier clock) {
        this.clock = clock;
        return this;
    }
}
