/** A token on the board. Identity plus one mutable integer. */
public final class Player {

    private final String name;
    private int position;

    public Player(String name) {
        this(name, 0);
    }

    public Player(String name, int position) {
        this.name = name;
        this.position = position;
    }

    public String name() {
        return name;
    }

    public int position() {
        return position;
    }

    void moveTo(int square) {
        this.position = square;
    }

    @Override
    public String toString() {
        return name + "@" + position;
    }
}
