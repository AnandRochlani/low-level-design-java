/** A mutable shared object. Four threads will show why that hurts. */
public class MutableTally {

    private int paise = 0;

    public void add(int amount) {
        paise = paise + amount;   // read, add, write — three steps, not one
    }

    public int paise() {
        return paise;
    }
}
