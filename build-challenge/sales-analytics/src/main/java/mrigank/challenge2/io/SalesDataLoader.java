package mrigank.challenge2.io;

import mrigank.challenge2.model.SaleRecord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Reads a CSV file and returns a list of {@link SaleRecord}.
 *
 * A couple of small quality-of-life choices:
 * - skips blank lines
 * - skips comment lines that start with '#'
 * - treats the first line as a header
 *
 * If something goes wrong, we throw:
 * - {@link SalesDataException} for IO issues
 * - {@link MalformedCsvException} for a broken row (with line number + raw line)
 */
public class SalesDataLoader {

    public List<SaleRecord> load(Path csvPath) {
        try (var lines = Files.lines(csvPath)) {

            // We materialize lines after skipping the header so we can attach correct line numbers
            // while parsing (helpful when a file is messy).
            // when we parse each row.
            List<String> dataLines = lines
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .filter(s -> !s.startsWith("#"))
                    .skip(1)
                    .collect(toList());

            // Parse with line numbers (header is line 1, first data row is line 2, etc.)
            return dataLines.stream()
                    .map(new java.util.function.Function<String, SaleRecord>() {
                        int lineNumber = 1;
                        @Override public SaleRecord apply(String line) {
                            lineNumber++;
                            return SaleRecord.fromCsvLine(line, lineNumber);
                        }
                    })
                    .collect(toList());

        } catch (IOException e) {
            throw new SalesDataException("Failed to load CSV from path: " + csvPath, e);
        }
    }
}
