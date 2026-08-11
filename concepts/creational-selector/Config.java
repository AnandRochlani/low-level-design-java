// Question 1: "Is there exactly one of this thing?"
//
// The enum singleton — the safest Java singleton there is. One instance,
// created by the JVM, thread-safe and serialization-safe for free.
enum AppConfig {
    INSTANCE;

    private final String outputDir = "/var/reports";

    String outputDir() {
        return outputDir;
    }
}

// ...and the answer that scores better in an interview: don't reach for the
// global at all. Create ONE instance at startup and pass it in. Same "only one"
// guarantee, but the dependency is visible in the signature and a test can
// hand this class a temp directory.
final class ReportService {

    private final String outputDir;

    ReportService(String outputDir) {
        this.outputDir = outputDir;
    }

    String pathFor(String fileName) {
        return outputDir + "/" + fileName;
    }
}
