// Lesson 26 — SOLID violation drill. Runs the fixed version of all five rounds.
// Compile:  export JAVA_HOME=/opt/homebrew/opt/openjdk; export PATH=$JAVA_HOME/bin:$PATH; javac *.java
// Run:      java DrillDemo

public class DrillDemo {

    public static void main(String[] args) {

        System.out.println("== round 1 : SRP ==");
        Invoice invoice = new Invoice("Meera", 100000);
        System.out.println("  " + new InvoiceRenderer().render(invoice));
        new InvoiceRepository().save(invoice);

        System.out.println("== round 2 : OCP ==");
        System.out.println("  standard : " + new Shipping(new StandardRate()).quote(500));
        System.out.println("  express  : " + new Shipping(new ExpressRate()).quote(500));
        System.out.println("  same day : " + new Shipping(new SameDayRate()).quote(500));

        System.out.println("== round 3 : LSP ==");
        SavingsAccount savings = new SavingsAccount();
        savings.deposit(50000);
        savings.withdraw(20000);
        System.out.println("  savings balance : " + savings.balanceInPaise());
        FixedDeposit fd = new FixedDeposit();
        fd.deposit(100000);
        System.out.println("  fd at maturity  : " + fd.valueAtMaturity());

        System.out.println("== round 4 : ISP ==");
        Printer printer = new BasicPrinter();
        printer.print("report.pdf");
        OfficeMachine office = new OfficeMachine();
        office.scan("contract.pdf");

        System.out.println("== round 5 : DIP ==");
        new OrderService(new MySqlOrderRepo()).place("ORD-1");
        InMemoryOrderRepo fake = new InMemoryOrderRepo();
        new OrderService(fake).place("ORD-2");
        System.out.println("  test repo saw " + fake.count() + " order(s), no database needed");
    }
}
