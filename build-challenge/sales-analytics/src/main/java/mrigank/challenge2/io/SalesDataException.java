package mrigank.challenge2.io;

/**
 * Base exception for anything that goes wrong while loading/reading sales data.
 * RuntimeException keeps the main demo code clean, but tests still assert it properly.
 */
public class SalesDataException extends RuntimeException {
    public SalesDataException(String message) { super(message); }
    public SalesDataException(String message, Throwable cause) { super(message, cause); }
}
