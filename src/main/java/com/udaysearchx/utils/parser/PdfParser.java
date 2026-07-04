package com.udaysearchx.utils.parser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

/**
 * PdfParser — Extracts plain text from PDF files using Apache PDFBox.
 *
 * Features:
 *   - Handles single-page and multi-page PDFs
 *   - Preserves paragraph structure via PDFTextStripper's layout mode
 *   - Gracefully returns empty string for encrypted/protected PDFs
 *   - Delegates text normalisation to TextCleaner
 *
 * Thread-safety:
 *   PDFBox PDDocument is NOT thread-safe. Each call to extract() creates
 *   a new PDDocument instance inside a try-with-resources block.
 *   This class itself is stateless and safe to share across threads.
 *
 * Library: org.apache.pdfbox:pdfbox:3.x (declared in pom.xml)
 */
public class PdfParser implements DocumentParser {

    private static final Logger log = LoggerFactory.getLogger(PdfParser.class);

    @Override
    public String supportedExtension() {
        return ".pdf";
    }

    /**
     * Extracts all readable text from a PDF file.
     *
     * Algorithm:
     *   1. Load the PDF via PDDocument.load(file)
     *   2. Check for encryption — log warning and return empty if encrypted
     *   3. Use PDFTextStripper to extract text from all pages
     *   4. Clean and return via TextCleaner
     *
     * @param file  The PDF file to parse (must exist and be readable)
     * @return      Cleaned plain-text string
     * @throws IOException if PDFBox cannot open or read the file
     */
    @Override
    public String extract(File file) throws IOException {
        log.debug("PdfParser: extracting text from '{}'", file.getName());

        try (PDDocument document = PDDocument.load(file)) {

            // Check for encryption (password-protected PDFs cannot be parsed)
            if (document.isEncrypted()) {
                log.warn("PdfParser: '{}' is encrypted — returning empty text", file.getName());
                return "";
            }

            int pageCount = document.getNumberOfPages();
            log.debug("PdfParser: '{}' has {} page(s)", file.getName(), pageCount);

            PDFTextStripper stripper = new PDFTextStripper();

            // Preserve reading order layout (better for multi-column documents)
            stripper.setSortByPosition(true);

            String rawText = stripper.getText(document);
            String cleaned = TextCleaner.clean(rawText);

            log.info("PdfParser: '{}' — {} pages, ~{} words extracted",
                     file.getName(), pageCount, TextCleaner.wordCount(cleaned));

            return cleaned;
        }
    }
}
