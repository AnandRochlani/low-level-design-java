public record Vehicle(Registration registration, String size) {

    public Vehicle {
        if (!size.equals("SMALL") && !size.equals("LARGE")) {
            throw new IllegalArgumentException("size must be SMALL or LARGE, got: " + size);
        }
    }

    @Override
    public String toString() {
        return registration + " (" + size + ")";
    }
}
