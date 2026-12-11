package com.blac.lipas.util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Date utility using Java 8 java.time for deterministic calendar calculations
 * and consistent dd-MMM-yyyy display formatting across all screens.
 */
public final class DateUtil {
    public static final DateTimeFormatter DISPLAY_FMT =
            new DateTimeFormatterBuilder()
                    .parseCaseInsensitive()
                    .appendPattern("dd-MMM-yyyy")
                    .toFormatter(Locale.ENGLISH);

    public static final DateTimeFormatter ISO_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private DateUtil() {
    }

    public static String formatDisplay(LocalDate date) {
        return date == null ? "" : DISPLAY_FMT.format(date);
    }

    public static String formatDisplay(Date sqlDate) {
        return sqlDate == null ? "" : formatDisplay(sqlDate.toLocalDate());
    }

    public static String formatIso(LocalDate date) {
        return date == null ? "" : ISO_FMT.format(date);
    }

    /**
     * Parses either dd-MMM-yyyy (preferred legacy input) or yyyy-MM-dd (ISO).
     */
    public static LocalDate parseDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String text = raw.trim();
        try {
            return LocalDate.parse(text, DISPLAY_FMT);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(text, ISO_FMT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format (expected dd-MMM-yyyy): " + raw);
        }
    }

    public static Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    public static LocalDate fromSqlDate(Date sqlDate) {
        return sqlDate == null ? null : sqlDate.toLocalDate();
    }

    /**
     * Adds months with documented month-end clamping:
     * e.g., 31-Jan-2004 + 1 month = 29-Feb-2004; 31-Jan-2005 + 1 month = 28-Feb-2005.
     * Note: Schedule generation passes the original anchor day of month so subsequent
     * installments return to the original billing day where possible.
     */
    public static LocalDate addMonthsWithAnchor(LocalDate anchorDate, int monthsToAdd) {
        LocalDate target = anchorDate.plusMonths(monthsToAdd);
        int anchorDay = anchorDate.getDayOfMonth();
        int maxDay = YearMonth.from(target).lengthOfMonth();
        int effectiveDay = Math.min(anchorDay, maxDay);
        return target.withDayOfMonth(effectiveDay);
    }

    public static int calculateAge(LocalDate dob, LocalDate asOfDate) {
        if (dob == null || asOfDate == null) {
            return 0;
        }
        return Period.between(dob, asOfDate).getYears();
    }

    public static long daysBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(from, to);
    }

    public static int completedYearsBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) {
            return 0;
        }
        return Period.between(from, to).getYears();
    }

    public static int completedMonthsBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) {
            return 0;
        }
        return (int) ChronoUnit.MONTHS.between(from, to);
    }
}
