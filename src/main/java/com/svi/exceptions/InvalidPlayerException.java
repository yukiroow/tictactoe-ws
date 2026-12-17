package com.svi.exceptions;

public class InvalidPlayerException extends GameRuleException {
    private static final long serialVersionUID = 1L;

    public InvalidPlayerException(String message) {
        super(message);
    }
}
