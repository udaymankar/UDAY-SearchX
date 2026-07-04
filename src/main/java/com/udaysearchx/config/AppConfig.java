package com.udaysearchx.config;

/**
 * AppConfig — Application-wide constants loaded at startup.
 */
public final class AppConfig {

    // ── Application ──────────────────────────────────────────────
    public static final String APP_NAME    = "UDAY SearchX";
    public static final String APP_VERSION = "1.0.0";

    // ── Roles ────────────────────────────────────────────────────
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER  = "USER";

    // ── Session attribute keys ────────────────────────────────────
    public static final String SESSION_USER_ID  = "userId";
    public static final String SESSION_USERNAME = "username";
    public static final String SESSION_ROLE     = "role";

    // ── Upload ───────────────────────────────────────────────────
    public static final long   MAX_UPLOAD_BYTES = 50 * 1024 * 1024L; // 50 MB

    // ── Search ───────────────────────────────────────────────────
    public static final int    RESULTS_PER_PAGE = 10;

    // ── Allowed MIME types ───────────────────────────────────────
    public static final String[] ALLOWED_MIME_TYPES = {
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.ms-excel",
        "text/plain"
    };

    private AppConfig() {}
}
