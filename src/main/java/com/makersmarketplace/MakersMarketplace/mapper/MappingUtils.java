package com.makersmarketplace.MakersMarketplace.mapper;

import com.makersmarketplace.MakersMarketplace.exception.BadRequestException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Small helpers shared by the mappers and services so that request values are
 * normalised the same way everywhere (trimmed text, lower-cased email, ...).
 */
public final class MappingUtils {

    private MappingUtils() {}

    /** Trims a value; blank or null becomes null. Used for optional fields. */
    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** Emails are stored trimmed and lower-cased so uniqueness is case-insensitive. */
    public static String normalizeEmail(String email) {
        String trimmed = trimToNull(email);
        return trimmed == null ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    /** For PATCH: a required field may be omitted (null) but never blanked. */
    public static String requireNotBlank(String value, String field) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            throw new BadRequestException(field + " must not be blank");
        }
        return trimmed;
    }

    /** Prices are always held with two decimals, so 80 is stored and returned as 80.00. */
    public static BigDecimal toMoney(BigDecimal amount) {
        return amount == null ? null : amount.setScale(2, RoundingMode.HALF_UP);
    }

    /** unitPrice × quantity, used for cart and order line totals. */
    public static BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
