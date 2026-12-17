package com.svi.exceptions;

public abstract class GameRuleException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected GameRuleException(String message) {
        super(message);
    }
}
