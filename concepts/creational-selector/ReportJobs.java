// Factory Method: the steps are fixed, the PRODUCT varies by subclass.
// Nobody edits ReportJob to add a new kind of job — they extend it.
abstract class ReportJob {

    // the factory method: the one hole subclasses fill
    protected abstract Exporter createExporter();

    // the fixed algorithm, written once, inherited by everyone
    final String run(String data) {
        Exporter exporter = createExporter();
        return exporter.export(data);
    }
}

final class InvoiceJob extends ReportJob {
    @Override
    protected Exporter createExporter() {
        return new PdfExporter();
    }
}

final class PayrollJob extends ReportJob {
    @Override
    protected Exporter createExporter() {
        return new CsvExporter();
    }
}
