package com.airtribe.meditrack.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * DateUtil — date/time helper methods.
 */
public final class DateUtil {

    public static final DateTimeFormatter DATE_FMT     = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private DateUtil() {}

    public static String format(LocalDateTime dt) {
        return dt.format(DATETIME_FMT);
    }

    public static LocalDateTime parse(String s) {
        try {
            return LocalDateTime.parse(s, DATETIME_FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date-time '" + s +
                    "'. Expected format: dd-MM-yyyy HH:mm", e);
        }
    }

    public static boolean isFuture(LocalDateTime dt) {
        return dt.isAfter(LocalDateTime.now());
    }

    public static boolean isToday(LocalDateTime dt) {
        return dt.toLocalDate().equals(LocalDate.now());
    }
}
