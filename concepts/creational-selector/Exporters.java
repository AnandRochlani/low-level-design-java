// Question 2: "Does the caller know the concrete type?"
//
// If the type is chosen from DATA (a string, an enum, a request field), put the
// choice in exactly one place: a Simple Factory.
interface Exporter {
    String export(String content);
}

final class PdfExporter implements Exporter {
    @Override
    public String export(String content) {
        return "[PDF] " + content;
    }
}

final class CsvExporter implements Exporter {
    @Override
    public String export(String content) {
        return "[CSV] " + content;
    }
}

// Simple Factory: not a GoF pattern, just one static method that owns the
// switch. Callers say WHAT they want, never HOW it is built.
final class ExporterFactory {

    private ExporterFactory() {
    }

    static Exporter create(String format) {
        return switch (format) {
            case "pdf" -> new PdfExporter();
            case "csv" -> new CsvExporter();
            default -> throw new IllegalArgumentException("Unknown format: " + format);
        };
    }
}
