// ROUND 1 — Single Responsibility Principle
// Lesson 26 · Drill: find and fix 5 SOLID violations
//
// BROKEN: three different teams have a reason to edit this one class.
//   - finance changes the tax rate      -> edit InvoiceBad
//   - design changes the print layout   -> edit InvoiceBad
//   - the DBA migrates the table        -> edit InvoiceBad

class InvoiceBad {

    private final String customer;
    private final int amountInPaise;

    InvoiceBad(String customer, int amountInPaise) {
        this.customer = customer;
        this.amountInPaise = amountInPaise;
    }

    int totalWithTax() {
        return amountInPaise + amountInPaise * 18 / 100;
    }

    String render() {
        return "INVOICE  " + customer + "  Rs." + totalWithTax() / 100;
    }

    void save() {
        System.out.println("  [db] INSERT INTO invoices VALUES ('" + customer + "')");
    }
}

// FIXED: one class, one reason to change.

record Invoice(String customer, int amountInPaise) {

    int totalWithTax() {
        return amountInPaise + amountInPaise * 18 / 100;
    }
}

class InvoiceRenderer {

    String render(Invoice invoice) {
        return "INVOICE  " + invoice.customer() + "  Rs." + invoice.totalWithTax() / 100;
    }
}

class InvoiceRepository {

    void save(Invoice invoice) {
        System.out.println("  [db] INSERT INTO invoices VALUES ('" + invoice.customer() + "')");
    }
}
