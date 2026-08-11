import java.util.List;
import java.util.Optional;

/**
 * Gate 2, as an interface.
 *
 * Assignment policy is the thing this business changes every quarter --
 * nearest, highest-rated, batched, incentive-weighted. Strategy, and the reason
 * FoodDeliveryService never has to be reopened when the policy changes.
 */
public interface PartnerAssignment {

    String name();

    /** Empty means "nobody" -- which is a legitimate business outcome, not an error. */
    Optional<DeliveryPartner> pick(List<DeliveryPartner> pool, Order order);
}
