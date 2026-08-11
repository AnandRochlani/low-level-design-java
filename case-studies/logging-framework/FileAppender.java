import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Appends one line per event to a file. Flushed on every write, so the demo can read it back. */
public final class FileAppender implements Appender {

    private final String name;
    private final Path path;
    private final LogFormatter formatter;
    private final BufferedWriter writer;

    public FileAppender(String name, Path path, LogFormatter formatter) {
        this.name = name;
        this.path = path;
        this.formatter = formatter;
        try {
            this.writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot open log file " + path, e);
        }
    }

    @Override
    public void append(LogEvent event) {
        try {
            writer.write(formatter.format(event));
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            // A logger must never take the application down. Report once, keep serving.
            System.err.println("    [logging] file appender failed: " + e.getMessage());
        }
    }

    @Override
    public void close() {
        try {
            writer.close();
        } catch (IOException ignored) {
            // Closing a log file is not worth an exception on the way out.
        }
    }

    public Path path() {
        return path;
    }

    @Override
    public String name() {
        return name;
    }
}
