import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The whole trip lifecycle, and the only place that says which move is legal.
 *
 * The transition table is data. Adding a state edits this table, not the
 * fifteen call sites that would otherwise each need a new if.
 */
public enum TripState {

    REQUESTED,
    MATCHED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    private static final Map<TripState, Set<TripState>> NEXT = Map.of(
            REQUESTED, EnumSet.of(MATCHED, CANCELLED),
            MATCHED, EnumSet.of(IN_PROGRESS, CANCELLED),
            IN_PROGRESS, EnumSet.of(COMPLETED),
            COMPLETED, EnumSet.noneOf(TripState.class),
            CANCELLED, EnumSet.noneOf(TripState.class));

    public boolean canMoveTo(TripState next) {
        return NEXT.get(this).contains(next);
    }

    public boolean isTerminal() {
        return NEXT.get(this).isEmpty();
    }

    public Set<TripState> legalNext() {
        return NEXT.get(this);
    }
}
