package com.svi.exceptions;

/**
 * Thrown when a record file cannot be written.
 */
public class RecordWriteException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RecordWriteException(String message) {
        super(message);
    }

    public RecordWriteException(String message, Throwable cause) {
        super(message, cause);
    }
}
