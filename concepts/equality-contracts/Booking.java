/** Natural order = the one order that is intrinsic to the type. Everything else is a Comparator. */
public record Booking(String id, String customer, int amountPaise, int seats)
        implements Comparable<Booking> {

    @Override
    public int compareTo(Booking other) {
        return id.compareTo(other.id);   // ids are the natural order
    }

    @Override
    public String toString() {
        return id + "/" + customer + "/Rs." + (amountPaise / 100) + "/" + seats + "s";
    }
}
