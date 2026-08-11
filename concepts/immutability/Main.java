import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class Main {

    public static void main(String[] args) throws Exception {
        System.out.println("== 1. the leak, live ==");
        LeakyPlaylist leaky = LeakyPlaylist.of("Focus", "Intro", "Chorus", "Outro");
        System.out.println("  playlist  : " + leaky.tracks() + "  size=" + leaky.size());

        List<String> borrowed = leaky.tracks();
        borrowed.clear();
        borrowed.add("Advert");
        System.out.println("  caller did: tracks().clear(); tracks().add(\"Advert\")");
        System.out.println("  playlist  : " + leaky.tracks() + "  size=" + leaky.size());

        System.out.println("== 2. the other end of the same leak ==");
        List<String> caller = new ArrayList<>(List.of("A", "B"));
        LeakyPlaylist fromCaller = new LeakyPlaylist("Gym", caller);
        System.out.println("  playlist  : " + fromCaller.tracks());
        caller.add("Sneaked in later");
        System.out.println("  playlist  : " + fromCaller.tracks() + "   <- nobody called a setter");

        System.out.println("== 3. the fix: copy in, unmodifiable out ==");
        List<String> caller2 = new ArrayList<>(List.of("A", "B"));
        SafePlaylist safe = new SafePlaylist("Gym", caller2);
        caller2.add("Sneaked in later");
        System.out.println("  playlist  : " + safe.tracks() + "   <- caller's later add ignored");
        try {
            safe.tracks().clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("  tracks().clear() -> " + e.getClass().getSimpleName()
                    + " (message: " + e.getMessage() + ")");
        }

        System.out.println("== 4. change without mutation ==");
        SafePlaylist v1 = new SafePlaylist("Focus", List.of("Intro"));
        SafePlaylist v2 = v1.plus("Chorus");
        System.out.println("  v1 : " + v1.tracks());
        System.out.println("  v2 : " + v2.tracks());
        System.out.println("  v1 unchanged after v2 was built = " + v1.tracks().equals(List.of("Intro")));

        System.out.println("== 5. why concurrency gets easy ==");
        MutableTally tally = new MutableTally();
        runFourThreads(() -> tally.add(1));
        System.out.println("  mutable  : expected 200000 paise, got " + tally.paise() + " paise");

        AtomicReference<Money> total = new AtomicReference<>(new Money(0));
        runFourThreads(() -> total.updateAndGet(m -> m.plus(new Money(1))));
        System.out.println("  immutable: expected " + new Money(200000) + ", got " + total.get());
    }

    private static void runFourThreads(Runnable step) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < 50_000; i++) {
                    step.run();
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
