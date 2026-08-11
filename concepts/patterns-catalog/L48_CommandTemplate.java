// Lesson 48 — Command & Template Method
// Section 9 · The rest of the catalog (good to know)
// Build:  export JAVA_HOME=/opt/homebrew/opt/openjdk; export PATH=$JAVA_HOME/bin:$PATH; javac *.java
// Run:    java L48Demo

import java.util.ArrayDeque;
import java.util.Deque;

// ---------------------------------------------------------------- COMMAND
// A request becomes an object. Because it is an object, it can be stored,
// queued, logged — and reversed.

interface EditorCommand {
    void execute();
    void undo();
}

class Document {

    private final StringBuilder text = new StringBuilder();

    void append(String s) {
        text.append(s);
    }

    void deleteLast(int n) {
        text.delete(text.length() - n, text.length());
    }

    String read() {
        return text.toString();
    }
}

class TypeCommand implements EditorCommand {

    private final Document doc;
    private final String typed;

    TypeCommand(Document doc, String typed) {
        this.doc = doc;
        this.typed = typed;
    }

    @Override public void execute() { doc.append(typed); }
    @Override public void undo()    { doc.deleteLast(typed.length()); }
}

class CommandHistory {

    private final Deque<EditorCommand> done = new ArrayDeque<>();

    void run(EditorCommand command) {
        command.execute();
        done.push(command);
    }

    void undo() {
        if (!done.isEmpty()) done.pop().undo();
    }
}

// -------------------------------------------------------- TEMPLATE METHOD
// The skeleton is fixed and final. Only the named steps vary.

abstract class ReportExporter {

    // final: no subclass reorders the steps
    final String export(String row) {
        return header() + format(row) + footer();
    }

    protected abstract String header();

    protected abstract String format(String row);

    // hook: optional override
    protected String footer() { return ""; }
}

class CsvExporter extends ReportExporter {

    @Override protected String header() { return "name,amount\n"; }
    @Override protected String format(String row) { return row.replace(' ', ','); }
}

class JsonExporter extends ReportExporter {

    @Override protected String header() { return "{\"rows\":["; }
    @Override protected String format(String row) { return "\"" + row + "\""; }
    @Override protected String footer() { return "]}"; }
}

class L48Demo {

    public static void main(String[] args) {
        Document doc = new Document();
        CommandHistory history = new CommandHistory();

        history.run(new TypeCommand(doc, "Hello"));
        history.run(new TypeCommand(doc, " world"));
        System.out.println("after typing : " + doc.read());

        history.undo();
        System.out.println("after undo   : " + doc.read());

        System.out.println("csv          : " + new CsvExporter().export("rent 5000"));
        System.out.println("json         : " + new JsonExporter().export("rent 5000"));
    }
}
