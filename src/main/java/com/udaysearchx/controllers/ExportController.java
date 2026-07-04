package com.udaysearchx.controllers;

import com.udaysearchx.services.ExportService;
import com.udaysearchx.services.SearchService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * ExportController — Streams search results as downloadable CSV or PDF.
 *
 * URL Mappings:
 *   GET /export?format=csv&keyword=...  → CSV download
 *   GET /export?format=pdf&keyword=...  → PDF download
 *
 * Phase 5 — Export & Polish
 */
@WebServlet(name = "ExportController", urlPatterns = "/export")
public class ExportController extends HttpServlet {

    private ExportService  exportService;
    private SearchService  searchService;

    @Override
    public void init() {
        this.exportService = new ExportService();
        this.searchService = new SearchService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String format  = req.getParameter("format");   // csv | pdf
        String keyword = req.getParameter("keyword");

        // TODO: Phase 5
        // 1. Rebuild SearchQuery from params (no pagination limit for export)
        // 2. searchService.search(query, userId) → results
        // 3. if "csv": resp.setContentType("text/csv"), set Content-Disposition header,
        //              exportService.exportToCsv(results, resp.getOutputStream())
        // 4. if "pdf": resp.setContentType("application/pdf"), set Content-Disposition header,
        //              exportService.exportToPdf(results, keyword, resp.getOutputStream())
    }
}
