package com.udaysearchx.utils.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * TxtParser — Extracts plain text from .txt files using Java NIO.
 *
 * Encoding detection strategy (in order):
 *   1. Try UTF-8  (most common, preferred)
 *   2. Try ISO-8859-1 (Latin-1 fallback for legacy files)
 *   3. Try Windows-1252 (common for Windows-generated .txt files)
 *
 * This heuristic covers the vast majority of real-world plain-text files
 * without requiring a third-party charset detection library.
 *
 * Thread-safety: This class is stateless and fully thread-safe.
 *
 * No external library required — uses java.nio.file.Files.readAllBytes().
 */
public class TxtParser implements DocumentParser {

    private static final Logger log = LoggerFactory.getLogger(TxtParser.class);

    /** Encoding candidates tried in order. */
    private static final Charset[] ENCODING_CANDIDATES = {
        StandardCharsets.UTF_8,
        StandardCharsets.ISO_8859_1,
        Charset.forName("windows-1252")
    };

    @Override
    public String supportedExtension() {
        return ".txt";
    }

    /**
     * Reads and cleans all text from a .txt file.
     *
     * Algorithm:
     *   1. Read all bytes via Files.readAllBytes() (simplest for files ≤ 50 MB)
     *   2. Attempt decoding with UTF-8 — if result contains replacement char (U+FFFD),
     *      fall back to ISO-8859-1 then windows-1252
     *   3. Pass decoded string through TextCleaner
     *
     * @param file The .txt file (must exist and be readable)
     * @return     Cleaned plain-text string
     * @throws IOException if the file cannot be read
     */
    @Override
    public String extract(File file) throws IOException {
        log.debug("TxtParser: reading '{}'", file.getName());

        byte[] bytes = Files.readAllBytes(file.toPath());

        if (bytes.length == 0) {
            log.warn("TxtParser: '{}' is empty", file.getName());
            return "";
        }

        String decoded = decode(bytes, file.getName());
        String cleaned = TextCleaner.clean(decoded);

        log.info("TxtParser: '{}' — {} bytes → ~{} words extracted",
                 file.getName(), bytes.length, TextCleaner.wordCount(cleaned));

        return cleaned;
    }

    // ── Private ───────────────────────────────────────────────────

    /**
     * Attempts to decode bytes using each candidate encoding.
     * Falls back through the list until a clean decode is found.
     * If all encodings produce replacement characters, the last result is returned.
     */
    private String decode(byte[] bytes, String filename) {
        String result = null;

        for (Charset charset : ENCODING_CANDIDATES) {
            String candidate = new String(bytes, charset);

            // U+FFFD (REPLACEMENT CHARACTER) appears when decoding fails
            if (!candidate.contains("\uFFFD")) {
                log.debug("TxtParser: '{}' decoded as {}", filename, charset.name());
                return candidate;
            }

            // Keep first failed attempt as fallback
            if (result == null) result = candidate;
        }

        log.warn("TxtParser: '{}' — could not cleanly decode with any charset, "
                 + "using UTF-8 with replacement characters", filename);
        return result;
    }
}
