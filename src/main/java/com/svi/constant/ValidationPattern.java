package com.svi.constant;

public final class ValidationPattern {
    public static final String UUID =
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";
    public static final String PLAYER_NAME = "[^,\\r\\n]+";
    public static final String LOBBY_CODE = "[^,\\r\\n/]+";
    public static final String DATE_SAVE = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";
    public static final String SYMBOL = "[XO]";

    private ValidationPattern() {
    }
}
