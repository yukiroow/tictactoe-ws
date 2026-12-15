package com.svi.exceptions;

public class RecordReadException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RecordReadException(String message) {
        super(message);
    }

    public RecordReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
