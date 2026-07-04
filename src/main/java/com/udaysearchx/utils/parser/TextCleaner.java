package com.udaysearchx.utils.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * TextCleaner — Shared text normalisation utility used by all DocumentParser implementations.
 *
 * Responsibilities:
 *   1. Strip null/blank input safely
 *   2. Normalise line endings  (CR+LF → LF, CR → LF)
 *   3. Collapse consecutive blank lines  (3+ newlines → 2)
 *   4. Collapse horizontal whitespace   (multiple spaces/tabs → single space)
 *   5. Trim leading/trailing whitespace
 *   6. Enforce a maximum character limit to prevent memory overflow on large files
 *
 * All methods are static and thread-safe.
 */
public final class TextCleaner {

    private static final Logger log = LoggerFactory.getLogger(TextCleaner.class);

    /**
     * Maximum number of characters returned by clean().
     * A 500K-char string is approximately 500 KB — safe for MySQL TEXT columns.
     */
    public static final int MAX_TEXT_LENGTH = 500_000;

    private TextCleaner() {}

    // ── Public API ────────────────────────────────────────────────

    /**
     * Cleans raw extracted text with default max length (MAX_TEXT_LENGTH).
     *
     * @param raw  Raw text as returned by the parsing library (may be null)
     * @return     Normalised plain-text string, at most MAX_TEXT_LENGTH characters
     */
    public static String clean(String raw) {
        return clean(raw, MAX_TEXT_LENGTH);
    }

    /**
     * Cleans raw extracted text with a custom character limit.
     *
     * @param raw      Raw text (may be null)
     * @param maxChars Maximum characters to return
     * @return         Normalised string
     */
    public static String clean(String raw, int maxChars) {
        if (raw == null || raw.isBlank()) return "";

        String result = raw
            // 1. Normalise line endings
            .replace("\r\n", "\n")
            .replace("\r",   "\n")
            // 2. Collapse 3+ consecutive blank lines into 2
            .replaceAll("\n{3,}", "\n\n")
            // 3. Collapse horizontal whitespace (spaces + tabs) to a single space
            .replaceAll("[ \t]+", " ")
            // 4. Trim leading/trailing whitespace
            .trim();

        // 5. Enforce max length
        if (result.length() > maxChars) {
            log.warn("Extracted text truncated from {} to {} chars", result.length(), maxChars);
            // Truncate at a word boundary if possible
            result = truncateAtWordBoundary(result, maxChars);
        }

        return result;
    }

    /**
     * Strips all non-alphanumeric characters except spaces and newlines.
     * Used when the extracted text will be passed directly to the keyword tokeniser.
     */
    public static String cleanForIndexing(String text) {
        if (text == null || text.isBlank()) return "";
        return text.toLowerCase()
                   .replaceAll("[^a-z0-9\\s]", " ")
                   .replaceAll("\\s+", " ")
                   .trim();
    }

    /**
     * Counts approximate word count in cleaned text.
     * Useful for logging and document metadata.
     */
    public static int wordCount(String text) {
        if (text == null || text.isBlank()) return 0;
        return text.trim().split("\\s+").length;
    }

    // ── Private ───────────────────────────────────────────────────

    /**
     * Truncates at the last space before maxChars to avoid cutting mid-word.
     */
    private static String truncateAtWordBoundary(String text, int maxChars) {
        String sub = text.substring(0, maxChars);
        int lastSpace = sub.lastIndexOf(' ');
        return (lastSpace > maxChars - 200) ? sub.substring(0, lastSpace) : sub;
    }
}
