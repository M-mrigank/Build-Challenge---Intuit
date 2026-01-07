package mrigank.challenge2.service;

import mrigank.challenge2.model.SaleRecord;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Predicate;

import static java.util.stream.Collectors.*;

/**
 * The analytics layer.
 *
 * Everything here is implemented using Streams on purpose (that’s the challenge requirement),
 * but the goal is still readability: short pipelines, clear method names, predictable return types.
 */
public class SalesAnalyzer {

    private final List<SaleRecord> records;

    public SalesAnalyzer(List<SaleRecord> records) {
        this.records = List.copyOf(Objects.requireNonNull(records, "records"));
    }

    /** A general-purpose filter hook (useful for region/category/etc.) */
    public List<SaleRecord> filterSales(Predicate<SaleRecord> predicate) {
        return records.stream()
                .filter(Objects.requireNonNull(predicate))
                .collect(toList());
    }

    /** Inclusive date range filter. */
    public List<SaleRecord> getSalesByDateRange(LocalDate startInclusive, LocalDate endInclusive) {
        Objects.requireNonNull(startInclusive, "startInclusive");
        Objects.requireNonNull(endInclusive, "endInclusive");

        return records.stream()
                .filter(r -> !r.getDate().isBefore(startInclusive) && !r.getDate().isAfter(endInclusive))
                .collect(toList());
    }

    /** Total sales grouped by region. */
    public Map<String, Double> getTotalSalesByRegion() {
        return records.stream()
                .collect(groupingBy(SaleRecord::getRegion, summingDouble(SaleRecord::getTotalAmount)));
    }

    /** Grand total across all records (explicit reduce() to satisfy the requirement). */
    public double getGrandTotalSales() {
        return records.stream()
                .map(SaleRecord::getTotalAmount)
                .reduce(0.0, Double::sum);
    }

    /** Average sale amount grouped by product category. */
    public Map<String, Double> getAverageSaleByCategory() {
        return records.stream()
                .collect(groupingBy(
                        SaleRecord::getProductCategory,
                        averagingDouble(SaleRecord::getTotalAmount)
                ));
    }

    /** Multi-dimensional grouping: region -> category -> total sales. */
    public Map<String, Map<String, Double>> getTotalSalesByRegionAndCategory() {
        return records.stream()
                .collect(groupingBy(
                        SaleRecord::getRegion,
                        groupingBy(SaleRecord::getProductCategory, summingDouble(SaleRecord::getTotalAmount))
                ));
    }

    /** Top N salespeople by total sales (descending). */
    public List<Map.Entry<String, Double>> getTopSalespersons(int n) {
        if (n <= 0) return List.of(); // nothing to rank

        return records.stream()
                .collect(groupingBy(SaleRecord::getSalesperson, summingDouble(SaleRecord::getTotalAmount)))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(n)
                .collect(toList());
    }

    /** Month-by-month sales totals (sorted by month). */
    public Map<YearMonth, Double> getMonthlySalesTrend() {
        return records.stream()
                .collect(groupingBy(
                        r -> YearMonth.from(r.getDate()),
                        TreeMap::new, // keeps months sorted for nicer reports
                        summingDouble(SaleRecord::getTotalAmount)
                ));
    }

    /** Overall statistics (count/sum/min/max/average). */
    public DoubleSummaryStatistics getOverallSalesStatistics() {
        return records.stream()
                .collect(summarizingDouble(SaleRecord::getTotalAmount));
    }

    /** Biggest single transaction, if any. */
    public Optional<SaleRecord> getLargestSingleSale() {
        return records.stream()
                .max(Comparator.comparingDouble(SaleRecord::getTotalAmount));
    }

    /**
     * Simple “one screen” report to show off the API in the demo.
     */
    public String generateSummaryReport() {
        DoubleSummaryStatistics stats = getOverallSalesStatistics();

        String topSalesperson = getTopSalespersons(1).stream().findFirst()
                .map(e -> e.getKey() + " (" + formatMoney(e.getValue()) + ")")
                .orElse("N/A");

        String topRegion = getTotalSalesByRegion().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + formatMoney(e.getValue()) + ")")
                .orElse("N/A");

        String largestSale = getLargestSingleSale()
                .map(r -> r.getTransactionId() + " [" + r.getSalesperson() + "] " + formatMoney(r.getTotalAmount()))
                .orElse("N/A");

        return new StringBuilder()
                .append("=== Sales Summary Report ===\n")
                .append("Transactions: ").append(stats.getCount()).append("\n")
                .append("Total Sales: ").append(formatMoney(stats.getSum())).append("\n")
                .append("Average Sale: ").append(formatMoney(stats.getAverage())).append("\n")
                .append("Min Sale: ").append(formatMoney(stats.getMin())).append("\n")
                .append("Max Sale: ").append(formatMoney(stats.getMax())).append("\n")
                .append("Top Salesperson: ").append(topSalesperson).append("\n")
                .append("Top Region: ").append(topRegion).append("\n")
                .append("Largest Single Sale: ").append(largestSale).append("\n")
                .toString();
    }

    private static String formatMoney(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }
}
