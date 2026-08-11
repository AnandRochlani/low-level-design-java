public record Ticket(String id, Vehicle vehicle, int slot) {

    @Override
    public String toString() {
        return id + " -> slot " + slot + " for " + vehicle;
    }
}
