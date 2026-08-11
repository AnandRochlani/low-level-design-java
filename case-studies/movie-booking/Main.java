import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {

    public static void main(String[] args) throws Exception {
        Show show = new Show("SH-1", "Interstellar", "19:30");
        show.addSeat(new Seat("A5", SeatType.GOLD, 45000));
        show.addSeat(new Seat("A6", SeatType.GOLD, 45000));

        long t0 = 1_000_000L;                       // fixed clock, no real sleeping
        SeatLockProvider locks = new SeatLockProvider(300_000);   // 5-minute hold
        BookingService service = new BookingService(locks);

        System.out.println("== 1. simple hold and pay ==");
        Booking b1 = service.hold(show, "A6", "asha", t0);
        System.out.println("  held A6 for asha -> " + b1.id() + " " + b1.status() + " " + b1.amountLabel());
        System.out.println("  paid? " + service.pay(b1, t0 + 60_000) + " -> " + b1.status());

        System.out.println("== 2. 50 threads race for seat A5 ==");
        int threads = 50;
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch startGun = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicInteger winners = new AtomicInteger();
        StringBuilder winnerName = new StringBuilder();

        for (int i = 0; i < threads; i++) {
            final String user = "user-" + i;
            pool.submit(() -> {
                try {
                    startGun.await();                       // everyone blocks, then goes at once
                    Booking b = service.hold(show, "A5", user, t0);
                    if (b != null) {
                        winners.incrementAndGet();
                        synchronized (winnerName) { winnerName.append(user); }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        startGun.countDown();
        done.await();
        pool.shutdown();

        System.out.println("  threads that tried : " + threads);
        System.out.println("  holds granted      : " + winners.get());
        System.out.println("  lock holder        : " + locks.holderOf("A5"));

        System.out.println("== 3. the loser cannot pay ==");
        Booking ghost = new Booking("BK-FAKE", "user-99", "A5", 45000);
        System.out.println("  someone else pays for A5? " + service.pay(ghost, t0 + 10_000) + " -> " + ghost.status());

        System.out.println("== 4. hold expires after 5 minutes ==");
        Booking b2 = service.hold(show, "A5", "late-user", t0 + 400_000);
        System.out.println("  A5 re-holdable after expiry? " + (b2 != null));
        System.out.println("  new holder         : " + locks.holderOf("A5"));
        System.out.println("  paying after hold expired : " + service.pay(b2, t0 + 900_000) + " -> " + b2.status());

        System.out.println("== 5. seat actually sold ==");
        Booking b3 = service.hold(show, "A5", "final-user", t0 + 1_000_000);
        System.out.println("  held A5 for final-user -> " + b3.id());
        System.out.println("  paid? " + service.pay(b3, t0 + 1_010_000) + " -> " + b3.status());
        System.out.println("  A6 sold? " + service.isSold("A6") + " | A5 sold? " + service.isSold("A5"));
        Booking b4 = service.hold(show, "A5", "too-late", t0 + 2_000_000);
        System.out.println("  can anyone hold a SOLD seat? " + (b4 != null));
    }
}
