public enum Direction {
    UP, DOWN, IDLE;

    /** +1 for UP, -1 for DOWN, 0 for IDLE -- lets the car move without a branch. */
    public int step() {
        return this == UP ? 1 : this == DOWN ? -1 : 0;
    }
}
