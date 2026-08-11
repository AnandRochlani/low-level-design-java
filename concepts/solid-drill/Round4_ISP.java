// ROUND 4 — Interface Segregation Principle
//
// BROKEN: one fat interface forces a cheap printer to implement — and stub out —
// two features it does not have.

interface MultiFunctionDevice {

    void print(String doc);

    void scan(String doc);

    void fax(String doc, String number);
}

class BasicPrinterBad implements MultiFunctionDevice {

    public void print(String doc) {
        System.out.println("  printing " + doc);
    }

    public void scan(String doc) {
        throw new UnsupportedOperationException("no scanner on this model");
    }

    public void fax(String doc, String number) {
        throw new UnsupportedOperationException("no fax on this model");
    }
}

// FIXED: three small role interfaces. Implement only what you can do.

interface Printer {

    void print(String doc);
}

interface DocScanner {

    void scan(String doc);
}

interface FaxUnit {

    void fax(String doc, String number);
}

class BasicPrinter implements Printer {

    public void print(String doc) {
        System.out.println("  printing " + doc);
    }
}

class OfficeMachine implements Printer, DocScanner, FaxUnit {

    public void print(String doc) {
        System.out.println("  printing " + doc);
    }

    public void scan(String doc) {
        System.out.println("  scanning " + doc);
    }

    public void fax(String doc, String number) {
        System.out.println("  faxing " + doc + " to " + number);
    }
}
