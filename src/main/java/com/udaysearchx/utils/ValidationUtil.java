package com.udaysearchx.utils;

import java.util.regex.Pattern;

/**
 * ValidationUtil — Stateless input validation helpers used across
 * the service layer. All methods are null-safe.
 */
public final class ValidationUtil {

    // ── Patterns ──────────────────────────────────────────────────
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    );

    /** Letters, digits, underscores; 3–50 chars */
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9_]{3,50}$"
    );

    private static final int MIN_PASSWORD_LENGTH = 8;

    private ValidationUtil() {}

    // ── Public validators ─────────────────────────────────────────

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Basic HTML-entity sanitisation to neutralise XSS in user input.
     * Use OWASP Java HTML Sanitizer for richer content.
     */
    public static String sanitize(String input) {
        if (input == null) return null;
        return input.trim()
                    .replace("&",  "&amp;")
                    .replace("<",  "&lt;")
                    .replace(">",  "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'",  "&#x27;");
    }
}
