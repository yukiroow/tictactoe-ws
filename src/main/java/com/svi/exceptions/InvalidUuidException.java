package com.svi.exceptions;

public class InvalidUuidException extends RuntimeException {
    public InvalidUuidException() {
        super("Invalid UUID");
    }
}
