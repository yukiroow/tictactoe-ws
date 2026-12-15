package com.svi.exceptions;

/**
 * Thrown when a record file exists but cannot be read or parsed.
 */
public class RecordReadException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RecordReadException(String message) {
        super(message);
    }

    public RecordReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
