package mrigank.challenge2.io;

import mrigank.challenge2.model.SaleRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SalesDataLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void load_shouldParseValidCsv() throws Exception {
        Path csv = tempDir.resolve("sales.csv");
        Files.writeString(csv,
                "transactionId,date,region,salesperson,productCategory,quantity,unitPrice\n" +
                "T1,2025-01-01,North,Alice,Software,2,10.00\n"
        );

        SalesDataLoader loader = new SalesDataLoader();
        List<SaleRecord> records = loader.load(csv);

        assertEquals(1, records.size());
        assertEquals("T1", records.get(0).getTransactionId());
        assertEquals(20.00, records.get(0).getTotalAmount(), 1e-9);
    }

    @Test
    void load_shouldThrowOnMissingFile() {
        SalesDataLoader loader = new SalesDataLoader();
        assertThrows(SalesDataException.class, () -> loader.load(tempDir.resolve("missing.csv")));
    }

    @Test
    void load_shouldThrowOnMalformedCsvLine() throws Exception {
        Path csv = tempDir.resolve("bad.csv");
        Files.writeString(csv,
                "transactionId,date,region,salesperson,productCategory,quantity,unitPrice\n" +
                "T1,not-a-date,North,Alice,Software,2,10.00\n"
        );

        SalesDataLoader loader = new SalesDataLoader();
        assertThrows(MalformedCsvException.class, () -> loader.load(csv));
    }
}
