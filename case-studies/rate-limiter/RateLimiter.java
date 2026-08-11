/**
 * The whole design, in two methods.
 *
 * Callers ask one question -- may this request through, yes or no -- and never
 * learn which algorithm answered. That is what makes the algorithm a
 * deployment decision instead of a rewrite.
 */
public interface RateLimiter {

    String name();

    /** True = let it through and count it. False = 429. */
    boolean allow(String clientId);
}
