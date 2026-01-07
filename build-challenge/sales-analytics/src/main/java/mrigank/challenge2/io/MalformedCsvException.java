package mrigank.challenge2.io;

/**
 * Thrown when a specific CSV row is broken (bad date, wrong column count, etc.).
 * Includes line number + the raw line to make debugging quick.
 */
public class MalformedCsvException extends SalesDataException {

    private final int lineNumber;
    private final String line;

    public MalformedCsvException(String message, int lineNumber, String line) {
        super("Line " + lineNumber + ": " + message + " | data='" + line + "'");
        this.lineNumber = lineNumber;
        this.line = line;
    }

    public MalformedCsvException(String message, int lineNumber, String line, Throwable cause) {
        super("Line " + lineNumber + ": " + message + " | data='" + line + "'", cause);
        this.lineNumber = lineNumber;
        this.line = line;
    }

    public int getLineNumber() { return lineNumber; }
    public String getLine() { return line; }
}
