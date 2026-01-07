package mrigank.challenge2.model;

import mrigank.challenge2.io.MalformedCsvException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * One row from the sales CSV.
 *
 * This class is intentionally plain:
 * - immutable (so it’s easy to reason about)
 * - validated (bad data fails fast)
 * - has a parser that throws errors with line numbers (debugging is quicker)
 *
 * Supported row shapes:
 *   7 columns: transactionId,date,region,salesperson,productCategory,quantity,unitPrice
 *   8 columns: transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount
 */
public final class SaleRecord {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final String transactionId;
    private final LocalDate date;
    private final String region;
    private final String salesperson;
    private final String productCategory;
    private final int quantity;
    private final double unitPrice;
    private final double totalAmount;

    public SaleRecord(
            String transactionId,
            LocalDate date,
            String region,
            String salesperson,
            String productCategory,
            int quantity,
            double unitPrice,
            double totalAmount
    ) {
        this.transactionId = requireNonBlank(transactionId, "transactionId");
        this.date = Objects.requireNonNull(date, "date");
        this.region = requireNonBlank(region, "region");
        this.salesperson = requireNonBlank(salesperson, "salesperson");
        this.productCategory = requireNonBlank(productCategory, "productCategory");

        if (quantity < 0) throw new IllegalArgumentException("quantity must be >= 0");
        if (unitPrice < 0) throw new IllegalArgumentException("unitPrice must be >= 0");
        if (totalAmount < 0) throw new IllegalArgumentException("totalAmount must be >= 0");

        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
    }

    /**
     * Parse a CSV line into a SaleRecord.
     * We keep it intentionally simple (split by comma) and document the assumption in the README.
     */
    public static SaleRecord fromCsvLine(String line, int lineNumber) {
        String[] parts = line.split(",", -1); // keep empty strings if a column is missing

        if (parts.length != 7 && parts.length != 8) {
            throw new MalformedCsvException(
                    "Expected 7 or 8 columns but got " + parts.length,
                    lineNumber,
                    line
            );
        }

        try {
            String transactionId = parts[0].trim();
            LocalDate date = LocalDate.parse(parts[1].trim(), DATE_FMT);
            String region = parts[2].trim();
            String salesperson = parts[3].trim();
            String category = parts[4].trim();
            int qty = Integer.parseInt(parts[5].trim());
            double unitPrice = Double.parseDouble(parts[6].trim());

            double totalAmount;
            if (parts.length == 8) {
                totalAmount = Double.parseDouble(parts[7].trim());
            } else {
                // compute using BigDecimal for stable money-ish rounding
                totalAmount = money(qty).multiply(money(unitPrice)).doubleValue(); // compute with stable rounding
            }

            return new SaleRecord(transactionId, date, region, salesperson, category, qty, unitPrice, totalAmount);
        } catch (Exception e) {
            throw new MalformedCsvException(
                    "Malformed CSV data: " + e.getMessage(),
                    lineNumber,
                    line,
                    e
            );
        }
    }

    private static BigDecimal money(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP);
    }

    private static String requireNonBlank(String v, String field) {
        if (v == null || v.isBlank()) {
            throw new IllegalArgumentException(field + " must be non-blank");
        }
        return v;
    }

    public String getTransactionId() { return transactionId; }
    public LocalDate getDate() { return date; }
    public String getRegion() { return region; }
    public String getSalesperson() { return salesperson; }
    public String getProductCategory() { return productCategory; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }
    public double getTotalAmount() { return totalAmount; }

    @Override
    public String toString() {
        return "SaleRecord{" +
                "transactionId='" + transactionId + '\'' +
                ", date=" + date +
                ", region='" + region + '\'' +
                ", salesperson='" + salesperson + '\'' +
                ", productCategory='" + productCategory + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalAmount=" + totalAmount +
                '}';
    }
}
