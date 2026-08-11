import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        EventBus bus = new EventBus();
        bus.subscribe(new ReputationEngine());
        bus.subscribe(new BadgeEngine());
        StackOverflow site = new StackOverflow(bus);

        User kabir = new User("u1", "Kabir");
        User meera = new User("u2", "Meera");
        User arjun = new User("u3", "Arjun");
        User rhea  = new User("u4", "Rhea");
        List<User> everyone = new ArrayList<>(List.of(kabir, meera, arjun, rhea));

        System.out.println("Q&A site | listeners: ReputationEngine, BadgeEngine | everyone starts at "
                + User.FLOOR + " rep");

        System.out.println("== 1. a question is posted ==");
        Question q = site.ask(kabir,
                "Why does my generic method not compile?",
                "The compiler says incompatible types on line 12.",
                List.of("java", "generics"));

        System.out.println("== 2. two answers, same Post machinery ==");
        Answer a1 = site.answer(q, meera, "You need a bounded wildcard: List<? extends Number>.");
        Answer a2 = site.answer(q, arjun, "Just cast it to Object and move on.");

        System.out.println("== 3. the question is upvoted (+5 to the asker) ==");
        site.vote(q, rhea, VoteType.UP);

        System.out.println("== 4. an answer is upvoted (+10, a different rule, same event) ==");
        site.vote(a1, rhea, VoteType.UP);

        System.out.println("== 5. the other answer banks some reputation too ==");
        site.vote(a2, meera, VoteType.UP);

        System.out.println("== 6. second upvote takes A-1 to score 2 - a badge fires by itself ==");
        site.vote(a1, kabir, VoteType.UP);

        System.out.println("== 7. a downvote costs the author 2 and the voter 1 (Rhea floors at 1) ==");
        site.vote(a2, rhea, VoteType.DOWN);

        System.out.println("== 8. rejected: you cannot vote on your own post ==");
        site.vote(a1, meera, VoteType.UP);

        System.out.println("== 9. rejected: you cannot vote twice ==");
        site.vote(a1, rhea, VoteType.UP);

        System.out.println("== 10. the asker accepts an answer (+15, two more badges) ==");
        site.accept(q, a1, kabir);

        System.out.println("== 11. rejected: only the asker accepts, and only once ==");
        site.accept(q, a2, rhea);
        site.accept(q, a2, kabir);

        System.out.println("== 12. a comment thread hangs off the same Post ==");
        site.comment(a1, arjun, "This fixed it for me too.");
        site.comment(a1, kabir, "Worked - thanks. Adding the wildcard was the whole bug.");
        System.out.println("  A-1 now has " + a1.comments().size() + " comments and score "
                + a1.score() + "; A-1 accepted? " + a1.isAccepted());

        System.out.println("== 13. a NEW listener, added at runtime, zero edits anywhere else ==");
        bus.subscribe(event -> {
            if (event instanceof DomainEvent.PostVoted voted && voted.type() == VoteType.UP) {
                System.out.println("     [notify] " + voted.post().author().name()
                        + ": your " + voted.post().kind() + " " + voted.post().id()
                        + " was upvoted by " + voted.voter().name());
            }
        });
        site.vote(a2, kabir, VoteType.UP);

        System.out.println("== 14. tag index (search is out of scope - this is a map) ==");
        System.out.println("  tag \"generics\" -> " + site.byTag("generics"));
        System.out.println("  tag \"kotlin\"   -> " + site.byTag("kotlin"));

        System.out.println("== 15. reputation board ==");
        printBoard(everyone);
    }

    /** Reporting, not domain logic - so it lives in the driver, not in the service. */
    private static void printBoard(List<User> users) {
        List<User> ranked = new ArrayList<>(users);
        ranked.sort(Comparator.comparingInt(User::reputation).reversed()
                .thenComparing(User::name));
        System.out.println("  rep   user      badges");
        for (User user : ranked) {
            List<String> labels = new ArrayList<>();
            for (Badge badge : user.badges()) {
                labels.add(badge.label());
            }
            System.out.printf("  %-5d %-9s %s%n", user.reputation(), user.name(),
                    labels.isEmpty() ? "-" : labels);
        }
    }
}
