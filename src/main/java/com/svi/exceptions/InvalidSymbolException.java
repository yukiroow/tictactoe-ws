package com.svi.exceptions;

public class InvalidSymbolException extends GameRuleException {
    private static final long serialVersionUID = 1L;

    public InvalidSymbolException(String message) {
        super(message);
    }
}
