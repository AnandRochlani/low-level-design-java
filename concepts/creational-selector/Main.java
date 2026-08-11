// Lesson 36 — The creational selector. One domain (report exporting), five
// answers, so the comparison is apples to apples.
public final class Main {

    public static void main(String[] args) {

        // Q1 — exactly one? Singleton, and the injected alternative.
        System.out.println("singleton   : " + AppConfig.INSTANCE.outputDir());
        System.out.println("injected    : " + new ReportService("/tmp/reports").pathFor("q3.pdf"));

        // Q2a — type chosen from data? Simple Factory.
        Exporter exporter = ExporterFactory.create("pdf");
        System.out.println("simpleFactory: " + exporter.export("Q3 revenue"));

        // Q2b — type chosen by subclass? Factory Method.
        System.out.println("factoryMethod: " + new InvoiceJob().run("INV-1042"));
        System.out.println("factoryMethod: " + new PayrollJob().run("PAY-2026-07"));

        // Q3 — a family that must match? Abstract Factory.
        Theme theme = new DarkTheme();
        System.out.println("abstractFact.: " + theme.chart().draw() + " + " + theme.table().draw());

        // Q4 — many optional parameters? Builder.
        Report report = Report.builder("Q3 Revenue", "2026-07..2026-09")
                .watermark("DRAFT")
                .landscape(true)
                .rowLimit(500)
                .build();
        System.out.println("builder      : " + report);
    }
}
