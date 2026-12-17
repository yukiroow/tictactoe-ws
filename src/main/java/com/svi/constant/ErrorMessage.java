package com.svi.constant;

public final class ErrorMessage {
    public static final String LOBBY_NOT_FOUND = "Lobby not found: %s";
    public static final String INVALID_LOBBY_RECORD = "Invalid lobby record";
    public static final String LOBBY_READ_FAILED = "Could not read lobby records: %s";
    public static final String LOBBY_WRITE_FAILED = "Could not write lobby record: %s";
    public static final String GAME_RECORD_NOT_FOUND = "Game record not found: %s";
    public static final String GAME_RECORD_READ_FAILED = "Could not read game record: %s";
    public static final String GAME_RECORD_WRITE_FAILED = "Could not write game record: %s";
    public static final String INVALID_FIELD_COUNT = "Invalid game record: expected 6 fields, found %d";
    public static final String GAME_ID_MISMATCH =
            "Invalid game record: gameId %s does not match requested game";
    public static final String INVALID_MOVE_RECORD = "Invalid game record: %s";
    public static final String PLAYER_RECORD_NOT_FOUND = "Player record not found: %s";
    public static final String PLAYER_RECORD_READ_FAILED = "Could not read player record: %s";
    public static final String PLAYER_RECORD_WRITE_FAILED = "Could not write player record: %s";
    public static final String RECORDS_DIRECTORY_READ_FAILED = "Could not read records directory: %s";
    public static final String RECORDS_DIRECTORY_CREATE_FAILED = "Could not create records directory: %s";
    public static final String INVALID_PLAYER_RECORD = "Invalid player record";
    public static final String MISSING_CONFIG_PARAMETER = "Missing required configuration parameter: %s";
    public static final String RECORD_COULD_NOT_BE_SAVED = "Record could not be saved.";
    public static final String RECORD_NOT_FOUND = "Record not found.";
    public static final String UNEXPECTED_EXCEPTION = "The server ran into an unexpected exception.";
    public static final String CORS_ORIGIN_NOT_ALLOWED = "Origin is not allowed.";
    public static final String INVALID_PLAYER_ID = "Invalid player UUID.";
    public static final String CREATOR_CANNOT_JOIN = "A creator cannot join their own lobby.";
    public static final String GAME_PLAYER_ID_CONFLICT = "Game and player UUIDs must differ.";
    public static final String SYMBOL_CHANGE = "A player cannot switch symbols.";
    public static final String SYMBOL_TAKEN = "Another player already owns this symbol.";
    public static final String POSITION_ALREADY_TAKEN = "This position is already taken.";

    private ErrorMessage() {
    }
}
