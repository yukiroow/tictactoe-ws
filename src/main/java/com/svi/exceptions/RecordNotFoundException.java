package com.svi.exceptions;

/**
 * Thrown when a record file requested by ID does not exist.
 */
public class RecordNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RecordNotFoundException(String message) {
        super(message);
    }
}
