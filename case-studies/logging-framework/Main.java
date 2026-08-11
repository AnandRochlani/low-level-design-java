import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Labelled scenarios for the logging-framework case study.
 *
 * <p>Every timestamp comes from an injected stepping clock, so the output is byte-for-byte
 * reproducible — including the async and back-pressure scenarios, where the drain thread is
 * started by hand rather than left to the scheduler.
 */
public final class Main {

    private static final Path MAIN_LOG = Path.of("out-main.log");
    private static final Path NAIVE_LOG = Path.of("out-naive.log");
    private static final Path FIXED_LOG = Path.of("out-fixed.log");
    private static final Path ASYNC_LOG = Path.of("out-async.log");
    private static final Path DROP_LOG = Path.of("out-drop.log");
    private static final Path BLOCK_LOG = Path.of("out-block.log");

    private static final AtomicLong TICK =
            new AtomicLong(Instant.parse("2026-08-03T09:00:00Z").toEpochMilli());

    public static void main(String[] args) throws Exception {
        for (Path p : List.of(MAIN_LOG, NAIVE_LOG, FIXED_LOG, ASYNC_LOG, DROP_LOG, BLOCK_LOG)) {
            Files.deleteIfExists(p);
        }

        LoggerConfig config = LoggerConfig.get().clock(() -> TICK.getAndAdd(1_000L));
        Logger log = Logger.of("com.shop.Checkout");

        System.out.println("MiniLog | config=singleton | clock=stepping (1s per event)");

        System.out.println("== 1. level filtering: rootLevel=INFO ==");
        ConsoleAppender console = new ConsoleAppender("console", LogFormatter.plain());
        config.rootLevel(LogLevel.INFO)
                .chain(new LevelHandler("console", LogLevel.DEBUG, List.of(console)));
        log.debug("cart hash recomputed");
        log.info("order 8812 placed");
        log.warn("payment retried once");
        log.error("inventory service timed out");
        System.out.println("    (the debug call printed nothing and allocated no LogEvent)");

        System.out.println("== 2. two appenders, one event ==");
        FileAppender mainFile = new FileAppender("file", MAIN_LOG, LogFormatter.json());
        LogHandler consoleHandler = new LevelHandler("console", LogLevel.DEBUG, List.of(console));
        consoleHandler.setNext(new LevelHandler("file", LogLevel.DEBUG, List.of(mainFile)));
        config.chain(consoleHandler);
        log.warn("stock low for SKU-4471");
        System.out.println("  " + MAIN_LOG + " now contains:");
        printFile(MAIN_LOG);

        System.out.println("== 3. same call site, different formatter ==");
        console.setFormatter(LogFormatter.json());
        log.info("order 8813 placed");
        console.setFormatter(LogFormatter.plain());
        log.info("order 8814 placed");
        System.out.println("    (Logger.java, LevelHandler.java and ConsoleAppender.java all unchanged)");

        System.out.println("== 4. WRONG TURN: a handler per level, first match wins ==");
        ConsoleAppender naiveConsole = new ConsoleAppender("console", LogFormatter.plain());
        FileAppender naiveFile = new FileAppender("audit", NAIVE_LOG, LogFormatter.plain());
        NaiveLevelHandler naive = new NaiveLevelHandler(LogLevel.ERROR, List.of(naiveConsole));
        naive.setNext(new NaiveLevelHandler(LogLevel.WARN, List.of(naiveConsole)))
                .setNext(new NaiveLevelHandler(LogLevel.INFO, List.of(naiveConsole, naiveFile)));
        System.out.println("  chain: ERROR -> WARN -> INFO   (audit file hangs off INFO)");
        naive.handle(event(LogLevel.INFO, "order 8815 placed"));
        naive.handle(event(LogLevel.ERROR, "payment gateway 500"));
        naive.handle(event(LogLevel.DEBUG, "cart hash recomputed"));
        naiveFile.close();
        System.out.println("  " + NAIVE_LOG + " contains:");
        printFile(NAIVE_LOG);
        System.out.println("    the ERROR printed to the console and is NOT in the audit file");
        System.out.println("    the DEBUG matched nobody and vanished with no trace at all");

        System.out.println("== 5. FIXED: a handler per destination, everybody forwards ==");
        ConsoleAppender fixedConsole = new ConsoleAppender("console", LogFormatter.plain());
        FileAppender fixedFile = new FileAppender("audit", FIXED_LOG, LogFormatter.plain());
        LogHandler fixed = new LevelHandler("console", LogLevel.DEBUG, List.of(fixedConsole));
        fixed.setNext(new LevelHandler("audit", LogLevel.INFO, List.of(fixedFile)));
        System.out.println("  chain: " + fixed.label() + " -> audit(>=INFO)");
        fixed.handle(event(LogLevel.INFO, "order 8815 placed"));
        fixed.handle(event(LogLevel.ERROR, "payment gateway 500"));
        fixed.handle(event(LogLevel.DEBUG, "cart hash recomputed"));
        fixed.closeChain();
        System.out.println("  " + FIXED_LOG + " contains:");
        printFile(FIXED_LOG);
        System.out.println("    ERROR is in the file, DEBUG stayed on the console, nothing vanished");

        System.out.println("== 6. async appender: drains on shutdown ==");
        FileAppender asyncTarget = new FileAppender("async-file", ASYNC_LOG, LogFormatter.plain());
        AsyncAppender async = new AsyncAppender(
                "async", asyncTarget, 64, AsyncAppender.Overflow.DROP, true);
        LogHandler asyncChain = new LevelHandler("async", LogLevel.DEBUG, List.of(async));
        config.chain(asyncChain);
        for (int i = 1; i <= 5; i++) {
            log.info("async line " + i);
        }
        System.out.println("  accepted=" + async.accepted() + " dropped=" + async.dropped());
        async.close();
        System.out.println("  after close(): queued=" + async.queued());
        printFile(ASYNC_LOG);

        System.out.println("== 7. bounded queue is full: DROP vs BLOCK ==");
        FileAppender dropTarget = new FileAppender("drop-file", DROP_LOG, LogFormatter.plain());
        AsyncAppender dropper = new AsyncAppender(
                "drop", dropTarget, 4, AsyncAppender.Overflow.DROP, false);
        for (int i = 1; i <= 10; i++) {
            dropper.append(event(LogLevel.INFO, "drop line " + i));
        }
        System.out.println("  DROP   capacity=4 offered=10 accepted=" + dropper.accepted()
                + " dropped=" + dropper.dropped() + "  (caller never waited)");
        dropper.start();
        dropper.close();
        System.out.println("  " + DROP_LOG + " kept " + Files.readAllLines(DROP_LOG).size() + " of 10 lines");

        FileAppender blockTarget = new FileAppender("block-file", BLOCK_LOG, LogFormatter.plain());
        AsyncAppender blocker = new AsyncAppender(
                "block", blockTarget, 4, AsyncAppender.Overflow.BLOCK, false);
        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 10; i++) {
                blocker.append(event(LogLevel.INFO, "block line " + i));
            }
        }, "app-thread");
        producer.start();
        Thread.sleep(150L);
        System.out.println("  BLOCK  capacity=4 offered=10 accepted=" + blocker.accepted()
                + " dropped=" + blocker.dropped()
                + "  producer still stuck? " + producer.isAlive());
        blocker.start();
        producer.join();
        blocker.close();
        System.out.println("  after drain: accepted=" + blocker.accepted()
                + " dropped=" + blocker.dropped());
        System.out.println("  " + BLOCK_LOG + " kept " + Files.readAllLines(BLOCK_LOG).size() + " of 10 lines");
    }

    private static LogEvent event(LogLevel level, String message) {
        return new LogEvent(LoggerConfig.get().clock().getAsLong(),
                Thread.currentThread().getName(), level, "com.shop.Checkout", message);
    }

    private static void printFile(Path path) throws IOException {
        for (String line : Files.readAllLines(path)) {
            System.out.println("    | " + line);
        }
    }
}
