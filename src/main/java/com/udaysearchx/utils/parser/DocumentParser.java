package com.udaysearchx.utils.parser;

import java.io.File;

/**
 * DocumentParser — Strategy interface for format-specific text extraction.
 *
 * Each implementation handles exactly one file format:
 *   PdfParser   → .pdf  (Apache PDFBox)
 *   DocxParser  → .docx (Apache POI XWPF)
 *   TxtParser   → .txt  (Java NIO, UTF-8)
 *
 * Implementations must be stateless and thread-safe.
 * FileParserService delegates to ParserFactory to obtain the correct instance.
 */
public interface DocumentParser {

    /**
     * Extracts all readable text from the given file.
     *
     * @param file  The file to parse (must exist, must match the format this parser handles)
     * @return      Cleaned, normalised plain-text string — never null
     * @throws Exception if the library cannot read or parse the file
     */
    String extract(File file) throws Exception;

    /**
     * Returns the file extension this parser handles (lowercase, with dot).
     * Example: ".pdf", ".docx", ".txt"
     * Used by ParserFactory for format matching.
     */
    String supportedExtension();
}
