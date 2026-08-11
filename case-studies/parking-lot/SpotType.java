public enum SpotType {
    MOTORCYCLE('M'), COMPACT('C'), LARGE('L');

    private final char code;

    SpotType(char code) {
        this.code = code;
    }

    public char code() {
        return code;
    }
}
