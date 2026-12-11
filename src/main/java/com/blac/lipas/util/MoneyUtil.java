package com.blac.lipas.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Central monetary arithmetic and rounding policy for LIPAS.
 * Policy: All currency values use BigDecimal with scale 2 and RoundingMode.HALF_UP.
 * Intermediate rate/factor calculations use scale 4 before rounding final currency amounts.
 */
public final class MoneyUtil {
    public static final int CURRENCY_SCALE = 2;
    public static final int RATE_SCALE = 4;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(CURRENCY_SCALE, ROUNDING_MODE);
    public static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    public static final BigDecimal ONE_THOUSAND = new BigDecimal("1000");

    private MoneyUtil() {
    }

    public static BigDecimal scale(BigDecimal amount) {
        if (amount == null) {
            return ZERO;
        }
        return amount.setScale(CURRENCY_SCALE, ROUNDING_MODE);
    }

    public static BigDecimal scaleRate(BigDecimal rate) {
        if (rate == null) {
            return BigDecimal.ZERO.setScale(RATE_SCALE, ROUNDING_MODE);
        }
        return rate.setScale(RATE_SCALE, ROUNDING_MODE);
    }

    public static BigDecimal parseAmount(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String cleaned = raw.trim().replace(",", "");
        return scale(new BigDecimal(cleaned));
    }

    public static BigDecimal add(BigDecimal a, BigDecimal b) {
        BigDecimal left = a == null ? ZERO : a;
        BigDecimal right = b == null ? ZERO : b;
        return scale(left.add(right));
    }

    public static BigDecimal subtract(BigDecimal a, BigDecimal b) {
        BigDecimal left = a == null ? ZERO : a;
        BigDecimal right = b == null ? ZERO : b;
        return scale(left.subtract(right));
    }

    public static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        if (a == null || b == null) {
            return ZERO;
        }
        return scale(a.multiply(b));
    }

    public static BigDecimal percentageOf(BigDecimal base, BigDecimal pct) {
        if (base == null || pct == null) {
            return ZERO;
        }
        return base.multiply(pct).divide(ONE_HUNDRED, CURRENCY_SCALE, ROUNDING_MODE);
    }

    public static BigDecimal max(BigDecimal a, BigDecimal b) {
        BigDecimal left = scale(a);
        BigDecimal right = scale(b);
        return left.compareTo(right) >= 0 ? left : right;
    }

    public static boolean isPositive(BigDecimal val) {
        return val != null && val.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Formats a BigDecimal using Indian numbering grouping (e.g. 10,00,000.00).
     */
    public static String formatInr(BigDecimal amount) {
        BigDecimal scaled = scale(amount);
        boolean negative = scaled.signum() < 0;
        String plain = scaled.abs().toPlainString();
        int dotIdx = plain.indexOf('.');
        String intPart = dotIdx >= 0 ? plain.substring(0, dotIdx) : plain;
        String decPart = dotIdx >= 0 ? plain.substring(dotIdx) : ".00";

        StringBuilder grouped = new StringBuilder();
        int len = intPart.length();
        if (len <= 3) {
            grouped.append(intPart);
        } else {
            String lastThree = intPart.substring(len - 3);
            String remaining = intPart.substring(0, len - 3);
            StringBuilder remFormatted = new StringBuilder();
            int count = 0;
            for (int i = remaining.length() - 1; i >= 0; i--) {
                remFormatted.insert(0, remaining.charAt(i));
                count++;
                if (count % 2 == 0 && i > 0) {
                    remFormatted.insert(0, ',');
                }
            }
            grouped.append(remFormatted).append(',').append(lastThree);
        }
        return (negative ? "-Rs. " : "Rs. ") + grouped.toString() + decPart;
    }
}
