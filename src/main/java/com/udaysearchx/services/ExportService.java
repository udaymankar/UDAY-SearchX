package com.udaysearchx.services;

import com.udaysearchx.models.SearchResult;

import java.io.OutputStream;
import java.util.List;

/**
 * ExportService — Exports search results as CSV or PDF.
 * Uses OpenCSV for CSV and OpenPDF for PDF generation.
 *
 * Phase 5 — Export & Polish
 */
public class ExportService {

    /**
     * Writes search results to the provided OutputStream as CSV.
     *
     * @param results     List of SearchResult objects to export
     * @param outputStream Target output stream (e.g. HttpServletResponse.getOutputStream())
     */
    public void exportToCsv(List<SearchResult> results, OutputStream outputStream) throws Exception {
        // TODO: Phase 5
        // 1. CSVWriter writer = new CSVWriter(new OutputStreamWriter(outputStream))
        // 2. writer.writeNext(new String[]{"Document", "File Type", "Size", "Uploader", "Upload Date"})
        // 3. For each result: writer.writeNext(...)
        // 4. writer.flush() + writer.close()
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    /**
     * Writes search results to the provided OutputStream as a formatted PDF.
     *
     * @param results     List of SearchResult objects to export
     * @param keyword     Search keyword (used in PDF title/header)
     * @param outputStream Target output stream
     */
    public void exportToPdf(List<SearchResult> results, String keyword,
                            OutputStream outputStream) throws Exception {
        // TODO: Phase 5
        // 1. Document pdf = new Document()
        // 2. PdfWriter.getInstance(pdf, outputStream)
        // 3. pdf.open() — write title, keyword, timestamp header
        // 4. For each result: add paragraph with doc name + snippet
        // 5. pdf.close()
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }
}
