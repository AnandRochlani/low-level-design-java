/** Side one of the marketplace. Pure identity + a delivery address. */
public record Customer(String id, String name, Location address) {

    @Override
    public String toString() {
        return name;
    }
}
