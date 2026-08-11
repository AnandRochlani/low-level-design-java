import java.util.List;

/**
 * One destination group with its own threshold: "everything at or above WARN goes to this file."
 *
 * <p>A second handler with a different threshold and different appenders links behind it, and
 * because the base class always forwards, both of them see the same event.
 */
public final class LevelHandler extends LogHandler {

    private final String label;
    private final LogLevel minLevel;
    private final List<Appender> appenders;

    public LevelHandler(String label, LogLevel minLevel, List<Appender> appenders) {
        this.label = label;
        this.minLevel = minLevel;
        this.appenders = List.copyOf(appenders);
    }

    @Override
    protected boolean accepts(LogEvent event) {
        return event.level().atLeast(minLevel);
    }

    @Override
    protected void write(LogEvent event) {
        for (Appender appender : appenders) {
            appender.append(event);
        }
    }

    @Override
    protected void closeOwnAppenders() {
        for (Appender appender : appenders) {
            appender.close();
        }
    }

    @Override
    public String label() {
        return label + "(>=" + minLevel + ")";
    }
}
