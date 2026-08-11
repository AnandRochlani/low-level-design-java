/** The record does the whole contract for you — and it also sorts. */
public record Seat(String row, int number) implements Comparable<Seat> {

    @Override
    public int compareTo(Seat other) {
        int byRow = row.compareTo(other.row);
        return byRow != 0 ? byRow : Integer.compare(number, other.number);
    }

    @Override
    public String toString() {
        return row + number;
    }
}
