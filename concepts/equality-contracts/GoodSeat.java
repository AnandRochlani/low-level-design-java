import java.util.Objects;

/** Same class, contract honoured: equal objects now report equal hash codes. */
public class GoodSeat {

    private final String row;
    private final int number;

    public GoodSeat(String row, int number) {
        this.row = row;
        this.number = number;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GoodSeat seat)) {
            return false;
        }
        return number == seat.number && row.equals(seat.row);
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, number);
    }

    @Override
    public String toString() {
        return row + number;
    }
}
