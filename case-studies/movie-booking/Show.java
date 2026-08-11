import java.util.LinkedHashMap;
import java.util.Map;

/** A screening: one movie, in one hall, at one time. The seats belong to the SHOW, not the movie. */
public class Show {

    private final String id;
    private final String movie;
    private final String startsAt;
    private final Map<String, Seat> seats = new LinkedHashMap<>();

    public Show(String id, String movie, String startsAt) {
        this.id = id;
        this.movie = movie;
        this.startsAt = startsAt;
    }

    public void addSeat(Seat seat) {
        seats.put(seat.id(), seat);
    }

    public Seat seat(String seatId) {
        return seats.get(seatId);
    }

    public String id() {
        return id;
    }

    public String describe() {
        return movie + " @ " + startsAt;
    }
}
