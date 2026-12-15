package com.svi.exceptions;

public class RecordWriteException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RecordWriteException(String message) {
        super(message);
    }

    public RecordWriteException(String message, Throwable cause) {
        super(message, cause);
    }
}
