import java.util.List;

/** Same class, two copies, zero leaks. */
public final class SafePlaylist {

    private final String name;
    private final List<String> tracks;

    public SafePlaylist(String name, List<String> tracks) {
        this.name = name;
        this.tracks = List.copyOf(tracks);   // copy IN
    }

    public List<String> tracks() {
        return tracks;                       // already unmodifiable, safe to hand out
    }

    public String name() {
        return name;
    }

    public int size() {
        return tracks.size();
    }

    /** Change = a new object, never a mutation. */
    public SafePlaylist plus(String track) {
        List<String> next = new java.util.ArrayList<>(tracks);
        next.add(track);
        return new SafePlaylist(name, next);
    }
}
