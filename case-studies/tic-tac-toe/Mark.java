/** The two things that can sit in a cell. Nothing else about the game lives here. */
public enum Mark {
    X, O;

    public Mark other() {
        return this == X ? O : X;
    }
}
