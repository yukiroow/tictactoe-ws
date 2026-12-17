package com.svi.exceptions;

public class InvalidPositionException extends GameRuleException {
    private static final long serialVersionUID = 1L;

    public InvalidPositionException(String message) {
        super(message);
    }
}
