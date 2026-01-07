package mrigank.challenge2;

import mrigank.challenge2.io.SalesDataLoader;
import mrigank.challenge2.service.SalesAnalyzer;

import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Small demo runner.
 *
 * Run without arguments to use the bundled sample CSV, or pass your own CSV path as the first arg.
 */
public class SalesAnalyticsApp {

    public static void main(String[] args) {
        Path path = (args.length > 0)
                ? Path.of(args[0])
                : Path.of("src/main/resources/sample-sales.csv");

        var loader = new SalesDataLoader();
        var records = loader.load(path);

        var analyzer = new SalesAnalyzer(records);

        System.out.println(analyzer.generateSummaryReport());

        System.out.println("--- Total Sales By Region ---");
        System.out.println(analyzer.getTotalSalesByRegion());

        System.out.println("--- Avg Sale By Category ---");
        System.out.println(analyzer.getAverageSaleByCategory());

        System.out.println("--- Total Sales By Region And Category ---");
        System.out.println(analyzer.getTotalSalesByRegionAndCategory());

        System.out.println("--- Top 2 Salespersons ---");
        System.out.println(analyzer.getTopSalespersons(2));

        System.out.println("--- Monthly Sales Trend ---");
        System.out.println(analyzer.getMonthlySalesTrend());

        System.out.println("--- Sales By Date Range (2025-01-01 to 2025-01-31) ---");
        System.out.println(analyzer.getSalesByDateRange(
                LocalDate.parse("2025-01-01"),
                LocalDate.parse("2025-01-31")
        ));
    }
}
