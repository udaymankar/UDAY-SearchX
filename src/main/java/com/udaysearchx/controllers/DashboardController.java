package com.udaysearchx.controllers;

import com.udaysearchx.config.AppConfig;
import com.udaysearchx.models.Bookmark;
import com.udaysearchx.models.DashboardStats;
import com.udaysearchx.models.Document;
import com.udaysearchx.models.SearchHistory;
import com.udaysearchx.services.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * DashboardController — Serves the user and admin dashboard pages.
 *
 *   GET /dashboard        → user dashboard (stats, recent docs, bookmarks, history)
 *   GET /dashboard/admin  → admin dashboard (all users, all docs, full audit) [Phase 9]
 */
@WebServlet(name = "DashboardController",
            urlPatterns = {"/dashboard", "/dashboard/admin"})
public class DashboardController extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

    private DashboardService dashboardService;

    @Override
    public void init() {
        this.dashboardService = new DashboardService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        switch (req.getServletPath()) {
            case "/dashboard"       -> handleUserDashboard(req, resp);
            case "/dashboard/admin" -> handleAdminDashboard(req, resp);
            default                 -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ── User Dashboard ────────────────────────────────────────────

    private void handleUserDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        long userId = (Long) session.getAttribute(AppConfig.SESSION_USER_ID);

        log.debug("Loading dashboard for userId={}", userId);

        try {
            DashboardStats      stats    = dashboardService.getStats(userId);
            List<Document>      recentDocs   = dashboardService.getRecentDocuments(userId);
            List<Bookmark>      bookmarks    = dashboardService.getRecentBookmarks(userId);
            List<SearchHistory> history      = dashboardService.getRecentSearchHistory(userId);

            req.setAttribute("stats",       stats);
            req.setAttribute("recentDocs",  recentDocs);
            req.setAttribute("bookmarks",   bookmarks);
            req.setAttribute("history",     history);
            req.setAttribute("activePage",  "dashboard");

        } catch (Exception e) {
            log.error("Failed to load dashboard data for userId={}", userId, e);
            req.setAttribute("dashboardError",
                "Unable to load dashboard data. Please try again later.");
        }

        req.getRequestDispatcher("/WEB-INF/jsp/dashboard/user.jsp")
           .forward(req, resp);
    }

    // ── Admin Dashboard ───────────────────────────────────────────

    private void handleAdminDashboard(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // TODO: Phase 9 — Admin dashboard with all users, all docs, audit log
        req.setAttribute("activePage", "admin");
        req.getRequestDispatcher("/WEB-INF/jsp/dashboard/admin.jsp")
           .forward(req, resp);
    }
}
