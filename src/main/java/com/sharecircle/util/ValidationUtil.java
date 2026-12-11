package com.sharecircle.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Server-side input validation and sanitization helpers.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9+\\-()\\s]{7,20}$");

    private static final Set<String> VALID_CONDITIONS =
            new HashSet<>(Arrays.asList("NEW", "LIKE_NEW", "GOOD", "FAIR"));
    private static final Set<String> VALID_RESOURCE_TYPES =
            new HashSet<>(Arrays.asList("LENDING", "DONATION"));
    private static final Set<String> VALID_AVAILABILITY =
            new HashSet<>(Arrays.asList("AVAILABLE", "RESERVED", "UNAVAILABLE"));

    private ValidationUtil() {}

    public static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isWithinLength(String value, int min, int max) {
        if (value == null) return false;
        int len = value.trim().length();
        return len >= min && len <= max;
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.length() <= 150 && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            return false;
        }
        String digits = phone.replaceAll("[^0-9]", "");
        return digits.length() >= 7 && digits.length() <= 15;
    }

    public static boolean isStrongPassword(String password) {
        return password != null && password.length() >= 6 && password.length() <= 100;
    }

    public static Integer parsePositiveInt(String raw) {
        if (isBlank(raw)) return null;
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseIntInRange(String raw, int min, int max) {
        if (isBlank(raw)) return null;
        try {
            int val = Integer.parseInt(raw.trim());
            return (val >= min && val <= max) ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean isValidCondition(String condition) {
        return condition != null && VALID_CONDITIONS.contains(condition);
    }

    public static boolean isValidResourceType(String type) {
        return type != null && VALID_RESOURCE_TYPES.contains(type);
    }

    public static boolean isValidAvailability(String availability) {
        return availability != null && VALID_AVAILABILITY.contains(availability);
    }
}
