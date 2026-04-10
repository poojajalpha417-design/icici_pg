package com.eyoga.payment.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class DateUtil {

    private static final DateTimeFormatter ICICI_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter ISO_FMT   = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtil() {}

    /** Format a LocalDate to ICICI's expected dd/MM/yyyy format */
    public static String toIciciDate(LocalDate date) {
        return date.format(ICICI_FMT);
    }

    /** Format a LocalDate to ISO yyyy-MM-dd for API responses */
    public static String toIsoDate(LocalDate date) {
        return date != null ? date.format(ISO_FMT) : null;
    }

    /** Parse ICICI dd/MM/yyyy date string to LocalDate */
    public static LocalDate fromIciciDate(String dateStr) {
        return LocalDate.parse(dateStr, ICICI_FMT);
    }
}
