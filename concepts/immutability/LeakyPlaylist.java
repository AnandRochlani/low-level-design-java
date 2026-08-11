import java.util.ArrayList;
import java.util.List;

/** The version almost everyone writes first. It leaks its insides twice. */
public class LeakyPlaylist {

    private final String name;
    private final List<String> tracks;

    public LeakyPlaylist(String name, List<String> tracks) {
        this.name = name;
        this.tracks = tracks;          // LEAK 1: stores the caller's list
    }

    public List<String> tracks() {
        return tracks;                 // LEAK 2: hands the internal list out
    }

    public String name() {
        return name;
    }

    public int size() {
        return tracks.size();
    }

    public static LeakyPlaylist of(String name, String... tracks) {
        return new LeakyPlaylist(name, new ArrayList<>(List.of(tracks)));
    }
}
