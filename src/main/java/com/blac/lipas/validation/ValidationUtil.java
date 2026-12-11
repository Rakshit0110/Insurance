package com.blac.lipas.validation;

import com.blac.lipas.util.DateUtil;
import com.blac.lipas.util.MoneyUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\- ]{7,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private ValidationUtil() {
    }

    public static boolean isBlank(String val) {
        return val == null || val.trim().isEmpty();
    }

    public static String trimToNull(String val) {
        if (val == null) {
            return null;
        }
        String t = val.trim();
        return t.isEmpty() ? null : t;
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return isBlank(email) || EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static LocalDate parseValidDate(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            return DateUtil.parseDate(raw);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static BigDecimal parsePositiveAmount(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            BigDecimal amt = MoneyUtil.parseAmount(raw);
            return (amt != null && amt.compareTo(BigDecimal.ZERO) > 0) ? amt : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static Integer parsePositiveInt(String raw) {
        if (isBlank(raw)) {
            return null;
        }
        try {
            int v = Integer.parseInt(raw.trim());
            return v > 0 ? Integer.valueOf(v) : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
