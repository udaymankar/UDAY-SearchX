package com.udaysearchx.controllers;

import com.udaysearchx.config.AppConfig;
import com.udaysearchx.models.SearchQuery;
import com.udaysearchx.models.SearchResult;
import com.udaysearchx.services.SearchService;
import com.udaysearchx.utils.PaginationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * SearchController — Handles document search requests.
 *
 *   GET  /search                → search.jsp (empty form)
 *   GET  /search?q=keyword      → results.jsp (inline GET search)
 *   GET  /search/advanced       → search.jsp (advanced filter panel open)
 *   POST /search                → execute search → results.jsp
 *
 * GET-based search is preferred for shareable, bookmarkable result URLs.
 */
@WebServlet(name = "SearchController",
            urlPatterns = {"/search", "/search/advanced"})
public class SearchController extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(SearchController.class);

    private SearchService searchService;

    @Override
    public void init() {
        this.searchService = new SearchService();
    }

    // ── GET ───────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String q = req.getParameter("q");

        // If a keyword is present on GET → execute search immediately (shareable URLs)
        if (q != null && !q.isBlank()) {
            executeSearch(req, resp);
        } else {
            // Blank GET → show the empty search form
            req.setAttribute("activePage", "search");
            req.getRequestDispatcher("/WEB-INF/jsp/search/search.jsp")
               .forward(req, resp);
        }
    }

    // ── POST ──────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Redirect POST to GET to make results URL shareable
        String q        = req.getParameter("q");
        String fileType = req.getParameter("fileType");
        String dateFrom = req.getParameter("dateFrom");
        String dateTo   = req.getParameter("dateTo");

        StringBuilder url = new StringBuilder(req.getContextPath() + "/search?q=");
        url.append(encodeParam(q));
        if (fileType != null && !fileType.isBlank()) url.append("&fileType=").append(encodeParam(fileType));
        if (dateFrom != null && !dateFrom.isBlank()) url.append("&dateFrom=").append(encodeParam(dateFrom));
        if (dateTo   != null && !dateTo.isBlank())   url.append("&dateTo=").append(encodeParam(dateTo));

        resp.sendRedirect(url.toString());
    }

    // ── Search execution ──────────────────────────────────────────

    private void executeSearch(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        long userId = (Long) session.getAttribute(AppConfig.SESSION_USER_ID);
        String clientIp = req.getRemoteAddr();

        // Build query from request params
        SearchQuery query = searchService.buildQuery(
            req.getParameter("q"),
            req.getParameter("fileType"),
            req.getParameter("dateFrom"),
            req.getParameter("dateTo"),
            req.getParameter("page")
        );

        List<SearchResult> results   = Collections.emptyList();
        int                total     = 0;
        PaginationUtil.PaginationInfo pagination = null;
        long               searchMs  = 0;

        try {
            long start = System.currentTimeMillis();

            total   = searchService.countResults(query, userId);
            pagination = PaginationUtil.build(query.getPage(), query.getPageSize(), total);

            // Re-set page to clamped value from pagination
            query.setPage(pagination.getCurrentPage());
            results = searchService.search(query, userId, clientIp);

            searchMs = System.currentTimeMillis() - start;

        } catch (Exception e) {
            log.error("Search failed for q='{}' userId={}", query.getKeyword(), userId, e);
            req.setAttribute("searchError",
                "Search is temporarily unavailable. Please try again.");
        }

        // Pass everything to results.jsp
        req.setAttribute("query",      query);
        req.setAttribute("results",    results);
        req.setAttribute("pagination", pagination);
        req.setAttribute("searchMs",   searchMs);
        req.setAttribute("activePage", "search");

        req.getRequestDispatcher("/WEB-INF/jsp/search/results.jsp")
           .forward(req, resp);
    }

    // ── Private helper ────────────────────────────────────────────

    private String encodeParam(String value) {
        if (value == null) return "";
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (Exception e) {
            return value;
        }
    }
}
