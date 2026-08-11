import java.util.List;
import java.util.Optional;

/** Closest free partner to the restaurant, inside a pickup radius. Ties break on id, so runs repeat. */
public final class NearestFreePartner implements PartnerAssignment {

    private final int maxPickupKm;

    public NearestFreePartner(int maxPickupKm) {
        this.maxPickupKm = maxPickupKm;
    }

    @Override
    public String name() {
        return "nearest-free (<=" + maxPickupKm + "km)";
    }

    @Override
    public Optional<DeliveryPartner> pick(List<DeliveryPartner> pool, Order order) {
        Location kitchen = order.restaurant().location();
        DeliveryPartner best = null;
        int bestKm = Integer.MAX_VALUE;
        for (DeliveryPartner p : pool) {
            if (!p.isFree()) {
                continue;
            }
            int km = p.location().kmTo(kitchen);
            if (km > maxPickupKm) {
                continue;
            }
            if (km < bestKm || (km == bestKm && best != null && p.id().compareTo(best.id()) < 0)) {
                best = p;
                bestKm = km;
            }
        }
        return Optional.ofNullable(best);
    }
}
