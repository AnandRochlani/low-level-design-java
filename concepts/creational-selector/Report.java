// Question 4: "Are there many OPTIONAL parameters?"
//
// Two required fields, three optional ones. A constructor would need eight
// overloads and the caller would still be counting commas. Builder names every
// argument at the call site and validates once, in build().
final class Report {

    private final String title;      // required
    private final String range;      // required
    private final String watermark;  // optional
    private final boolean landscape; // optional
    private final int rowLimit;      // optional

    private Report(Builder b) {
        this.title = b.title;
        this.range = b.range;
        this.watermark = b.watermark;
        this.landscape = b.landscape;
        this.rowLimit = b.rowLimit;
    }

    // required arguments go in here, so they cannot be forgotten
    static Builder builder(String title, String range) {
        return new Builder(title, range);
    }

    static final class Builder {

        private final String title;
        private final String range;
        private String watermark = "";
        private boolean landscape = false;
        private int rowLimit = 1000;

        private Builder(String title, String range) {
            this.title = title;
            this.range = range;
        }

        Builder watermark(String watermark) {
            this.watermark = watermark;
            return this; // returning `this` is what makes the chain work
        }

        Builder landscape(boolean landscape) {
            this.landscape = landscape;
            return this;
        }

        Builder rowLimit(int rowLimit) {
            this.rowLimit = rowLimit;
            return this;
        }

        // one validation point for the whole object
        Report build() {
            if (rowLimit <= 0) {
                throw new IllegalArgumentException("rowLimit must be > 0");
            }
            return new Report(this);
        }
    }

    @Override
    public String toString() {
        return title + " (" + range + ") watermark=" + watermark
                + " landscape=" + landscape + " rowLimit=" + rowLimit;
    }
}
