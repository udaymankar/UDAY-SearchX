package com.udaysearchx.services;

import com.udaysearchx.utils.parser.ParserFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * FileParserService — Thin service facade over the parser utility package.
 *
 * Delegates all format-specific extraction to ParserFactory, which routes
 * to the correct DocumentParser implementation:
 *   .pdf  → PdfParser  (Apache PDFBox)
 *   .docx → DocxParser (Apache POI XWPF)
 *   .txt  → TxtParser  (Java NIO, multi-charset fallback)
 *
 * This service is called by IndexingService in the background thread pool.
 * It is stateless and thread-safe.
 *
 * Phase 8: originally contained inline parser logic.
 * Phase 9: logic moved to utils/parser/. This class is now a clean facade.
 */
public class FileParserService {

    private static final Logger log = LoggerFactory.getLogger(FileParserService.class);

    // ── Public API ────────────────────────────────────────────────

    /**
     * Extracts readable text from a document at the given absolute path.
     * Format is detected from the file extension.
     *
     * @param filePath Absolute path to the stored file on disk
     * @return         Cleaned plain-text string (up to 500,000 characters)
     * @throws IllegalArgumentException  if the file path is blank or the file does not exist
     * @throws UnsupportedOperationException if the file extension has no registered parser
     * @throws Exception                 if the parsing library encounters an error
     */
    public String extractText(String filePath) throws Exception {

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }

        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("File not found: " + filePath);
        }

        log.debug("FileParserService: dispatching '{}'", file.getName());

        String text = ParserFactory.extractText(file);

        log.info("FileParserService: '{}' → {} chars extracted",
                 file.getName(), text.length());

        return text;
    }

    /**
     * Returns true if a parser is registered for the given filename's extension.
     * Used by DocumentService for pre-upload format validation.
     */
    public boolean isSupported(String filename) {
        return ParserFactory.supports(filename);
    }
}
