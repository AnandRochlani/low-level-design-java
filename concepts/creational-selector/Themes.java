// Question 3: "Are there FAMILIES of related products that must match?"
//
// A chart and a table on the same page must be styled the same way. A light
// chart beside a dark table is a bug you can see. Abstract Factory makes the
// mismatch impossible: you pick the family once, and every product agrees.
interface Chart {
    String draw();
}

interface Table {
    String draw();
}

// the abstract factory: one method per product in the family
interface Theme {
    Chart chart();

    Table table();
}

final class LightChart implements Chart {
    @Override
    public String draw() {
        return "chart on white";
    }
}

final class LightTable implements Table {
    @Override
    public String draw() {
        return "table with grey rules";
    }
}

final class DarkChart implements Chart {
    @Override
    public String draw() {
        return "chart on black";
    }
}

final class DarkTable implements Table {
    @Override
    public String draw() {
        return "table with hairline rules";
    }
}

final class LightTheme implements Theme {
    @Override
    public Chart chart() {
        return new LightChart();
    }

    @Override
    public Table table() {
        return new LightTable();
    }
}

final class DarkTheme implements Theme {
    @Override
    public Chart chart() {
        return new DarkChart();
    }

    @Override
    public Table table() {
        return new DarkTable();
    }
}
