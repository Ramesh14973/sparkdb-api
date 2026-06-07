package com.sparkdb.api.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class CollectionNameUtil {

    public static final String MSGIN_PREFIX = "msgin_";
    public static final String DN_PREFIX    = "dn_";

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private CollectionNameUtil() {}

    public static String msgInCollection() {
        return MSGIN_PREFIX + LocalDate.now().format(DATE_FMT);
    }

    public static String dnCollection() {
        return DN_PREFIX + LocalDate.now().format(DATE_FMT);
    }

    public static String msgInCollection(String date) {
        validateDate(date);
        return MSGIN_PREFIX + date;
    }

    public static String dnCollection(String date) {
        validateDate(date);
        return DN_PREFIX + date;
    }

    // Returns today's date string in yyyy:MM:dd format
    public static String today() {
        return LocalDate.now().format(DATE_FMT);
    }

    private static void validateDate(String date) {
        try {
            LocalDate.parse(date, DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format '" + date + "'. Expected yyyyMMdd (e.g. 20260607)");
        }
    }
}
