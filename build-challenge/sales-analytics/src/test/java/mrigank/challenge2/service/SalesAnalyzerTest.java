package mrigank.challenge2.service;

import mrigank.challenge2.model.SaleRecord;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SalesAnalyzerTest {

    private static List<SaleRecord> sampleRecords() {
        return List.of(
                new SaleRecord("T1", LocalDate.parse("2025-01-05"), "North", "Alice", "Software", 2, 100.0, 200.0),
                new SaleRecord("T2", LocalDate.parse("2025-01-10"), "North", "Bob", "Hardware", 1, 50.0, 50.0),
                new SaleRecord("T3", LocalDate.parse("2025-02-02"), "South", "Alice", "Hardware", 3, 20.0, 60.0)
        );
    }

    @Test
    void getTotalSalesByRegion_shouldSumCorrectly() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sampleRecords());
        Map<String, Double> totals = analyzer.getTotalSalesByRegion();

        assertEquals(250.0, totals.get("North"), 1e-9);
        assertEquals(60.0, totals.get("South"), 1e-9);
    }

    @Test
    void getAverageSaleByCategory_shouldAverageCorrectly() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sampleRecords());
        Map<String, Double> avg = analyzer.getAverageSaleByCategory();

        assertEquals(200.0, avg.get("Software"), 1e-9);
        assertEquals((50.0 + 60.0) / 2.0, avg.get("Hardware"), 1e-9);
    }

    @Test
    void getGrandTotalSales_shouldMatchSumOfAllRecords() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sampleRecords());
        assertEquals(310.0, analyzer.getGrandTotalSales(), 1e-9); // 200 + 50 + 60
    }

    @Test
    void getTopSalespersons_shouldReturnDescendingTotals() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sampleRecords());
        var top = analyzer.getTopSalespersons(2);

        assertEquals(2, top.size());
        assertEquals("Alice", top.get(0).getKey());
        assertEquals(260.0, top.get(0).getValue(), 1e-9);
    }

    @Test
    void getMonthlySalesTrend_shouldGroupByYearMonth() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sampleRecords());
        var trend = analyzer.getMonthlySalesTrend();

        assertEquals(2, trend.size());
        assertEquals(250.0, trend.get(YearMonth.of(2025, 1)), 1e-9);
        assertEquals(60.0, trend.get(YearMonth.of(2025, 2)), 1e-9);
    }

    @Test
    void getSalesByDateRange_shouldFilterInclusive() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sampleRecords());
        var filtered = analyzer.getSalesByDateRange(
                LocalDate.parse("2025-01-10"),
                LocalDate.parse("2025-02-02")
        );

        assertEquals(2, filtered.size());
        assertTrue(filtered.stream().anyMatch(r -> r.getTransactionId().equals("T2")));
        assertTrue(filtered.stream().anyMatch(r -> r.getTransactionId().equals("T3")));
    }

    @Test
    void generateSummaryReport_shouldContainKeyFields() {
        SalesAnalyzer analyzer = new SalesAnalyzer(sampleRecords());
        String report = analyzer.generateSummaryReport();

        assertTrue(report.contains("Transactions: 3"));
        assertTrue(report.contains("Total Sales:"));
        assertTrue(report.contains("Top Salesperson:"));
        assertTrue(report.contains("Top Region:"));
    }
}
