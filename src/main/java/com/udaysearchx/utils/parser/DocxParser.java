package com.udaysearchx.utils.parser;

import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

/**
 * DocxParser — Extracts plain text from DOCX files using Apache POI XWPF.
 *
 * Extraction strategy (in order):
 *   1. Body paragraphs  — all paragraph runs concatenated
 *   2. Table cells      — each cell content appended row-by-row
 *   3. Headers/Footers  — via XWPFWordExtractor as supplemental pass
 *
 * This dual-approach ensures table content (often containing key data)
 * is captured alongside paragraph prose.
 *
 * Thread-safety:
 *   XWPFDocument is NOT thread-safe. A new instance is created per extract()
 *   call and closed immediately via try-with-resources.
 *   This class itself is stateless.
 *
 * Library: org.apache.poi:poi-ooxml (declared in pom.xml)
 */
public class DocxParser implements DocumentParser {

    private static final Logger log = LoggerFactory.getLogger(DocxParser.class);

    @Override
    public String supportedExtension() {
        return ".docx";
    }

    /**
     * Extracts all text from a DOCX file:
     *   - Paragraphs (body text, headings, lists)
     *   - Table cell content
     *   - Headers and footers (via XWPFWordExtractor)
     *
     * @param file The .docx file (must exist and be readable)
     * @return     Cleaned plain-text string
     * @throws IOException if POI cannot open or read the file
     */
    @Override
    public String extract(File file) throws IOException {
        log.debug("DocxParser: extracting text from '{}'", file.getName());

        try (FileInputStream fis  = new FileInputStream(file);
             XWPFDocument   xwpf  = new XWPFDocument(fis)) {

            StringBuilder sb = new StringBuilder();

            // ── 1. Body paragraphs ─────────────────────────────────
            List<XWPFParagraph> paragraphs = xwpf.getParagraphs();
            for (XWPFParagraph p : paragraphs) {
                String text = p.getText();
                if (text != null && !text.isBlank()) {
                    sb.append(text).append('\n');
                }
            }

            // ── 2. Table cells ─────────────────────────────────────
            List<XWPFTable> tables = xwpf.getTables();
            for (XWPFTable table : tables) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        String cellText = cell.getText();
                        if (cellText != null && !cellText.isBlank()) {
                            sb.append(cellText).append(' ');
                        }
                    }
                    sb.append('\n');
                }
            }

            // ── 3. Headers and footers (via XWPFWordExtractor) ─────
            //    Re-opens with the already-parsed xwpf instance
            try (XWPFWordExtractor extractor = new XWPFWordExtractor(xwpf)) {
                // Extract includes headers/footers beyond body text
                // We only add if it's meaningfully different from paragraph text
                String full = extractor.getText();
                if (full != null && full.length() > sb.length()) {
                    // Append header/footer-specific content
                    sb.append('\n').append(full);
                }
            }

            String cleaned = TextCleaner.clean(sb.toString());
            log.info("DocxParser: '{}' — {} paragraphs, {} tables, ~{} words extracted",
                     file.getName(), paragraphs.size(), tables.size(),
                     TextCleaner.wordCount(cleaned));

            return cleaned;
        }
    }
}
