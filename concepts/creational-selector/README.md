# Creational Pattern Selector

> Singleton, simple factory, factory method, abstract factory and builder — in one run, so you can compare.

**Difficulty** ★☆☆ · **6 files** · **20 types** · compiles and runs on JDK 25 · **Patterns:** Singleton, Simple Factory, Factory Method, Abstract Factory, Builder

## The problem

The five creational approaches applied to the same reporting domain, so the difference between them is visible rather than definitional.

## What this implementation covers

- Singleton and its injected alternative
- Simple factory vs factory method
- Abstract factory for a family of related products
- Builder for many optional parameters

## Class diagram

```mermaid
classDiagram
    direction LR
    class AppConfig {
        <<enum>>
    }
    class Builder
    class Chart {
        <<interface>>
    }
    class CsvExporter
    class DarkChart
    class DarkTable
    class DarkTheme
    class Exporter {
        <<interface>>
    }
    class ExporterFactory
    class InvoiceJob
    class LightChart
    class LightTable
    class LightTheme
    class PayrollJob
    class PdfExporter
    class Report
    class ReportJob
    class ReportService
    class Table {
        <<interface>>
    }
    class Theme {
        <<interface>>
    }
    ReportJob <|-- InvoiceJob
    ReportJob <|-- PayrollJob
    Exporter <|.. CsvExporter
    Chart <|.. DarkChart
    Table <|.. DarkTable
    Theme <|.. DarkTheme
    Chart <|.. LightChart
    Table <|.. LightTable
    Theme <|.. LightTheme
    Exporter <|.. PdfExporter
```

<sub>Generated from the source by `tools/generate_docs.py` — it cannot drift.</sub>

## Design decisions worth defending

**One domain, five constructions**

Most pattern catalogues change the example with the pattern, which hides the actual selection criteria. Here only the construction mechanism changes.

## Run it

```bash
cd concepts/creational-selector
javac -d out $(find . -name '*.java')
java -cp out Main
```

<details>
<summary><b>Actual output</b> (captured from this code on JDK 25)</summary>

```text
singleton   : /var/reports
injected    : /tmp/reports/q3.pdf
simpleFactory: [PDF] Q3 revenue
factoryMethod: [PDF] INV-1042
factoryMethod: [CSV] PAY-2026-07
abstractFact.: chart on black + table with hairline rules
builder      : Q3 Revenue (2026-07..2026-09) watermark=DRAFT landscape=true rowLimit=500
```

</details>

---

*Part of [Low-Level Design in Java](../../README.md). Each system here is built step by step — requirements, class diagram, then code — in [Low-Level Design in Java: OOP, SOLID & 11 Design Patterns](https://www.udemy.com/course/low-level-design-java-lld-interview/?referralCode=94FF32AECCB2C9E278E9). For the distributed-systems half of the interview, see [System Design Fundamentals for Interviews](https://www.udemy.com/course/system-design-fundamental/?referralCode=4D123B9F202E6D906A73).*
