package com.svi.constant;

/**
 * Error messages returned by the application.
 */
public final class ErrorMessage {
    public static final String GAME_RECORD_NOT_FOUND = "Game record not found: %s";
    public static final String GAME_RECORD_READ_FAILED = "Could not read game record: %s";
    public static final String INVALID_FIELD_COUNT = "Invalid game record: expected 5 fields, found %d";
    public static final String GAME_ID_MISMATCH =
            "Invalid game record: gameId %s does not match requested game";
    public static final String INVALID_MOVE_RECORD = "Invalid game record: %s";

    private ErrorMessage() {
    }
}
