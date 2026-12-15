package com.svi.constant;

import java.time.format.DateTimeFormatter;

public final class DateTimeFormat {
    public static final String PATTERN = "yyyy-MM-dd HH:mm:ss";
    public static final DateTimeFormatter RECORD_FORMATTER = DateTimeFormatter.ofPattern(PATTERN);

    private DateTimeFormat() {
    }
}
