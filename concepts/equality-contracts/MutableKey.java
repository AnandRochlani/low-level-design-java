import java.util.Objects;

/** Contract honoured, but the fields move. A key that changes is a key that gets lost. */
public class MutableKey {

    private String row;
    private int number;

    public MutableKey(String row, int number) {
        this.row = row;
        this.number = number;
    }

    public void setRow(String row) {
        this.row = row;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof MutableKey key
                && number == key.number
                && row.equals(key.row);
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
