/** Writes to stdout. The formatter is swappable at runtime; the appender is not rewritten. */
public final class ConsoleAppender implements Appender {

    private final String name;
    private volatile LogFormatter formatter;

    public ConsoleAppender(String name, LogFormatter formatter) {
        this.name = name;
        this.formatter = formatter;
    }

    public void setFormatter(LogFormatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public void append(LogEvent event) {
        System.out.println("    " + formatter.format(event));
    }

    @Override
    public String name() {
        return name;
    }
}
