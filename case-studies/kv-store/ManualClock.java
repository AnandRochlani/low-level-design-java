/** A clock that only moves when you move it. This is what makes TTL tests deterministic. */
public final class ManualClock implements Clock {

    private long now;

    public ManualClock(long startMillis) {
        this.now = startMillis;
    }

    @Override
    public long nowMillis() {
        return now;
    }

    public void advance(long millis) {
        now += millis;
    }
}
