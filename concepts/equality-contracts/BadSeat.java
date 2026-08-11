/** equals() overridden, hashCode() forgotten. The single most common Java bug in an LLD round. */
public class BadSeat {

    private final String row;
    private final int number;

    public BadSeat(String row, int number) {
        this.row = row;
        this.number = number;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BadSeat seat)) {
            return false;
        }
        return number == seat.number && row.equals(seat.row);
    }

    // hashCode() deliberately NOT overridden

    @Override
    public String toString() {
        return row + number;
    }
}
