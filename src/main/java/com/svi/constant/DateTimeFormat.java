package com.svi.constant;

import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class DateTimeFormat {
    public static final String PATTERN = "uuuu-MM-dd HH:mm:ss";
    public static final DateTimeFormatter RECORD_FORMATTER =
            DateTimeFormatter.ofPattern(PATTERN).withResolverStyle(ResolverStyle.STRICT);

    private DateTimeFormat() {
    }
}
