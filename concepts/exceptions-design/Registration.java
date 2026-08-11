/** Validate in the compact constructor: an invalid Registration cannot exist. */
public record Registration(String value) {

    public Registration {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("registration is required");
        }
        if (!value.matches("[A-Z]{2}-\\d{2}-[A-Z]{2}-\\d{4}")) {
            throw new IllegalArgumentException("bad registration format: " + value);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
