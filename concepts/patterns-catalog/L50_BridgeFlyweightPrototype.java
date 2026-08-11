// Lesson 50 — Bridge, Flyweight & Prototype
// Section 9 · The rest of the catalog (good to know)
// Run: java L50Demo

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// ----------------------------------------------------------------- BRIDGE
// Two axes that vary independently: what the machine sells, and how it
// takes money. Bridge holds one axis as a field instead of a subclass.

interface PaymentMode {
    void collect(int paise);
}

class UpiPayment implements PaymentMode {
    @Override
    public void collect(int paise) {
        System.out.println("  [upi]  collected " + paise + " paise");
    }
}

class CardPayment implements PaymentMode {
    @Override
    public void collect(int paise) {
        System.out.println("  [card] collected " + paise + " paise");
    }
}

abstract class MachineMode {

    protected final PaymentMode payment;

    protected MachineMode(PaymentMode payment) {
        this.payment = payment;
    }

    abstract void serve();
}

class SnackMode extends MachineMode {

    SnackMode(PaymentMode payment) { super(payment); }

    @Override
    void serve() {
        payment.collect(2_000);
        System.out.println("  dropping a snack");
    }
}

class CoffeeMode extends MachineMode {

    CoffeeMode(PaymentMode payment) {
        super(payment);
    }

    @Override
    void serve() {
        payment.collect(3_500);
        System.out.println("  brewing a coffee");
    }
}

// -------------------------------------------------------------- FLYWEIGHT
// Intrinsic state (symbol + font) is shared. Extrinsic state (position)
// is passed in at call time.

final class Glyph {

    private final char symbol;
    private final String font;

    Glyph(char symbol, String font) {
        this.symbol = symbol;
        this.font = font;
    }

    void drawAt(int x, int y) {
        System.out.println("  '" + symbol + "' [" + font + "] at " + x + "," + y);
    }
}

class GlyphFactory {

    private final Map<String, Glyph> cache = new HashMap<>();

    Glyph glyphFor(char symbol, String font) {
        return cache.computeIfAbsent(symbol + "@" + font, key -> new Glyph(symbol, font));
    }

    int distinctGlyphs() {
        return cache.size();
    }
}

// -------------------------------------------------------------- PROTOTYPE
// Cloning an object that was expensive to build. Shallow vs deep matters.

class BoardLayout implements Cloneable {

    private final List<String> pieces;

    BoardLayout(List<String> pieces) {
        this.pieces = pieces;
    }

    List<String> pieces() {
        return pieces;
    }

    // SHALLOW: shares the list
    @Override
    public BoardLayout clone() {
        try {
            return (BoardLayout) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    // DEEP: copies the list
    BoardLayout deepCopy() {
        return new BoardLayout(new ArrayList<>(pieces));
    }
}

class L50Demo {

    public static void main(String[] args) {
        new SnackMode(new UpiPayment()).serve();
        new CoffeeMode(new CardPayment()).serve();

        GlyphFactory factory = new GlyphFactory();
        String text = "aaa";
        for (int i = 0; i < text.length(); i++) {
            factory.glyphFor(text.charAt(i), "Menlo").drawAt(i * 10, 0);
        }
        System.out.println("  glyph objects created: " + factory.distinctGlyphs());

        BoardLayout original = new BoardLayout(new ArrayList<>(List.of("Ke1", "Qd1")));

        BoardLayout shallow = original.clone();
        shallow.pieces().add("Ra1");
        System.out.println("shallow -> original now: " + original.pieces());

        BoardLayout deep = original.deepCopy();
        deep.pieces().add("Rh1");
        System.out.println("deep    -> original now: " + original.pieces());
    }
}
