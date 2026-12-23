package edu.sst.independentmakersmarketplace.mapper;

import edu.sst.independentmakersmarketplace.exception.InvalidRequestException;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Small helpers shared by the mappers and services so that request values are
 * normalised the same way everywhere (trimmed text, lower-cased email and tags).
 */
public final class MappingUtils {

    private MappingUtils() {}

    public static String trim(String value) {
        return value == null ? null : value.trim();
    }

    public static List<String> trimAll(List<String> values) {
        return values == null ? null : values.stream().map(MappingUtils::trim).toList();
    }

    /** Trims a value; blank or null becomes null. */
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
            throw new InvalidRequestException(field + " must not be blank");
        }
        return trimmed;
    }

    /** Tags are trimmed and lower-cased; duplicates such as "Ceramics" and "ceramics" collapse into one. */
    public static Set<String> normalizeTags(List<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        if (tags == null) {
            return normalized;
        }
        for (String tag : tags) {
            String trimmed = trimToNull(tag);
            if (trimmed != null) {
                normalized.add(trimmed.toLowerCase(Locale.ROOT));
            }
        }
        return normalized;
    }

    /** Tags are returned in alphabetical order, whether freshly written or loaded from the database. */
    public static List<String> tagList(Collection<String> tags) {
        return tags.stream().sorted().toList();
    }
}
