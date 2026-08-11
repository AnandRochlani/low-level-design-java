// Lesson 51 — Iterator, Mediator, Memento & Visitor
// Section 9 · The rest of the catalog (good to know)
// Run: java L51Demo

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

// --------------------------------------------------------------- ITERATOR
// Implement Iterable and the for-each loop works. That IS the pattern.

class Playlist implements Iterable<String> {

    private final String[] tracks;

    Playlist(String... tracks) {
        this.tracks = tracks;
    }

    @Override
    public Iterator<String> iterator() {
        return new Iterator<String>() {

            private int index = 0;

            @Override public boolean hasNext() { return index < tracks.length; }
            @Override public String next()     { return tracks[index++]; }
        };
    }
}

// --------------------------------------------------------------- MEDIATOR
// Members never hold references to each other. They only know the room.

interface ChatMediator {
    void join(Member member);
    void broadcast(String from, String message);
}

class ChatRoom implements ChatMediator {

    private final List<Member> members = new ArrayList<>();

    @Override
    public void join(Member member) {
        members.add(member);
    }

    @Override
    public void broadcast(String from, String message) {
        for (Member member : members) {
            if (!member.name().equals(from)) {
                member.receive(from, message);
            }
        }
    }
}

class Member {

    private final String name;
    private final ChatMediator room;

    Member(String name, ChatMediator room) {
        this.name = name;
        this.room = room;
    }

    String name() {
        return name;
    }

    void send(String message) {
        room.broadcast(name, message);
    }

    void receive(String from, String message) {
        System.out.println("  " + name + " <- " + from + ": " + message);
    }
}

// ---------------------------------------------------------------- MEMENTO
// The snapshot is opaque to the caretaker. Only the originator reads it.

record BoardSnapshot(String state) { }

class ChessBoard {

    private String state;

    ChessBoard(String state) {
        this.state = state;
    }

    void move(String notation) {
        state = state + " " + notation;
    }

    String describe() {
        return state;
    }

    BoardSnapshot save()                 { return new BoardSnapshot(state); }
    void restore(BoardSnapshot snapshot) { this.state = snapshot.state(); }
}

class MoveHistory {

    private final Deque<BoardSnapshot> snapshots = new ArrayDeque<>();

    void push(BoardSnapshot snapshot) {
        snapshots.push(snapshot);
    }

    BoardSnapshot pop() {
        return snapshots.pop();
    }
}

// ---------------------------------------------------------------- VISITOR
// Types are frozen. Operations are not — each new operation is a new visitor.

interface VisitableShape {
    double accept(ShapeVisitor visitor);
}

interface ShapeVisitor {
    double visit(CircleShape circle);
    double visit(SquareShape square);
}

record CircleShape(double radius) implements VisitableShape {
    @Override
    public double accept(ShapeVisitor visitor) {
        return visitor.visit(this);
    }
}

record SquareShape(double side) implements VisitableShape {
    @Override
    public double accept(ShapeVisitor visitor) {
        return visitor.visit(this);
    }
}

class AreaVisitor implements ShapeVisitor {

    @Override public double visit(CircleShape circle) { return Math.PI * circle.radius() * circle.radius(); }
    @Override public double visit(SquareShape square) { return square.side() * square.side(); }
}

class L51Demo {

    public static void main(String[] args) {
        for (String track : new Playlist("Kesariya", "Tum Hi Ho", "Channa Mereya")) {
            System.out.println("  playing " + track);
        }

        ChatMediator room = new ChatRoom();
        Member asha = new Member("Asha", room);
        Member ravi = new Member("Ravi", room);
        room.join(asha);
        room.join(ravi);
        asha.send("standup in 5");

        ChessBoard board = new ChessBoard("start");
        MoveHistory history = new MoveHistory();
        history.push(board.save());
        board.move("e4");
        System.out.println("after move: " + board.describe());
        board.restore(history.pop());
        System.out.println("after undo: " + board.describe());

        ShapeVisitor area = new AreaVisitor();
        List<VisitableShape> shapes = List.of(new CircleShape(1), new SquareShape(2));
        double total = 0;
        for (VisitableShape shape : shapes) {
            total += shape.accept(area);
        }
        System.out.printf("total area: %.2f%n", total);
    }
}
