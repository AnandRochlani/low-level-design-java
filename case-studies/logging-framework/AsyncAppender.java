import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Decorates any appender with a bounded queue and one drain thread.
 *
 * <p>The caller stops paying for I/O — but a bounded queue has to answer one question that has
 * no universally right answer: <b>when it is full, do we block the application, or drop the log
 * line?</b> Both are defensible. Silently doing neither (an unbounded queue) is not: that is an
 * OutOfMemoryError with extra steps.
 */
public final class AsyncAppender implements Appender {

    public enum Overflow { DROP, BLOCK }

    /** Poison pill: the worker stops when it sees this, and not before. */
    private static final LogEvent SHUTDOWN =
            new LogEvent(0L, "-", LogLevel.ERROR, "-", "__shutdown__");

    private final String name;
    private final Appender delegate;
    private final Overflow overflow;
    private final BlockingQueue<LogEvent> queue;
    private final Thread worker;

    private final AtomicLong accepted = new AtomicLong();
    private final AtomicLong dropped = new AtomicLong();

    public AsyncAppender(String name, Appender delegate, int capacity, Overflow overflow,
                         boolean autoStart) {
        this.name = name;
        this.delegate = delegate;
        this.overflow = overflow;
        this.queue = new ArrayBlockingQueue<>(capacity);
        this.worker = new Thread(this::drainLoop, "log-worker-" + name);
        this.worker.setDaemon(true);
        if (autoStart) {
            worker.start();
        }
    }

    /** Exposed so the demo can hold the drain thread and make back-pressure observable. */
    public void start() {
        worker.start();
    }

    @Override
    public void append(LogEvent event) {
        if (overflow == Overflow.BLOCK) {
            try {
                queue.put(event);            // waits for room: the application slows down
                accepted.incrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return;
        }
        if (queue.offer(event)) {            // returns immediately either way
            accepted.incrementAndGet();
        } else {
            dropped.incrementAndGet();       // the line is gone; at least we counted it
        }
    }

    private void drainLoop() {
        try {
            while (true) {
                LogEvent event = queue.take();
                if (event == SHUTDOWN) {
                    return;
                }
                delegate.append(event);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Drains everything still queued, then closes the destination. */
    @Override
    public void close() {
        try {
            queue.put(SHUTDOWN);
            worker.join(2_000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        delegate.close();
    }

    public long accepted() {
        return accepted.get();
    }

    public long dropped() {
        return dropped.get();
    }

    public int queued() {
        return queue.size();
    }

    @Override
    public String name() {
        return name;
    }
}
