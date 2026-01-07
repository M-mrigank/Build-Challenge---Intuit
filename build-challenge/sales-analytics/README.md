# Sales Analytics (Java Streams)

This repo is a small sales analytics app that reads a CSV file and answers the kinds of questions you’d typically see in a sales dashboard:
**totals**, **averages**, **trends**, and **top performers**.

The goal of this challenge is to implement the analytics using **Java Streams** (`filter`, `map`, `collect`, `groupingBy`, `summarizingDouble`, and `reduce`)
in a clean, readable way — and back it up with unit tests.

---

## What’s included

- **`SaleRecord`** – immutable model for one transaction row (with basic validation)
- **`SalesDataLoader`** – loads the CSV and converts each row into a `SaleRecord` (with useful error messages)
- **`SalesAnalyzer`** – analytics layer (Stream-based grouping + aggregation)
- **`SalesAnalyticsApp`** – demo runner using the bundled sample CSV
- **JUnit 5 tests** for the loader and analyzer

## Requirements

- **Java (JDK) 17+**

You do **not** need Maven installed because the repo includes the **Maven Wrapper**.

---

## Run with Maven Wrapper (recommended)

**Windows (PowerShell / CMD)**

```powershell
.\mvnw.cmd -q test
.\mvnw.cmd -q exec:java
```

**macOS / Linux**

```bash
./mvnw -q test
./mvnw -q exec:java
```

**Output**
```
=== Sales Summary Report ===
Transactions: 6
Total Sales: 9244.99
Average Sale: 1540.83
Min Sale: 995.00
Max Sale: 2400.00
Top Salesperson: Alice (3399.99)
Top Region: North (3650.00)
Largest Single Sale: T001 [Alice] 2400.00

--- Total Sales By Region ---
{West=995.0, South=3399.99, North=3650.0, East=1200.0}
--- Avg Sale By Category ---
{Services=1200.0, Hardware=1081.6633333333332, Software=2400.0}
--- Total Sales By Region And Category ---
{West={Hardware=995.0}, South={Software=2400.0, Hardware=999.99}, North={Hardware=1250.0, Software=2400.0}, East={Services=1200.0}}
--- Top 2 Salespersons ---
[Alice=3399.99, Charlie=3395.0]
--- Monthly Sales Trend ---
{2025-01=4649.99, 2025-02=3600.0, 2025-03=995.0}
--- Sales By Date Range (2025-01-01 to 2025-01-31) ---
[SaleRecord{transactionId='T001', date=2025-01-05, region='North', salesperson='Alice', productCategory='Software', quantity=2, unitPrice=1200.0, totalAmount=2400.0}, SaleRecord{transactionId='T002', date=2025-01-10, region='North', salesperson='Bob', productCategory='Hardware', quantity=5, unitPrice=250.0, totalAmount=1250.0}, SaleRecord{transactionId='T003', date=2025-01-20, region='South', salesperson='Alice', productCategory='Hardware', quantity=1, unitPrice=999.99, totalAmount=999.99}]
```
---

## Run with your own CSV

```powershell
.\mvnw.cmd -q exec:java -Dexec.args="C:\path\to\your-sales.csv"
```

---

## CSV format

Header is required. Two shapes are supported:

**7 columns** (totalAmount is computed)

```
transactionId,date,region,salesperson,productCategory,quantity,unitPrice
```

**8 columns** (totalAmount is provided)

```
transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount
```

Notes:
- `date` must be `YYYY-MM-DD` (ISO-8601).
- For simplicity, parsing assumes fields don’t contain embedded commas/quotes.

---

## Error handling

- File missing / IO issue → `SalesDataException`
- Bad row → `MalformedCsvException` (includes line number + the raw line)

---

## Assumptions

- If `totalAmount` isn’t present, it’s computed as `quantity * unitPrice`.
- Negative quantity / unitPrice / totalAmount are treated as invalid input.
