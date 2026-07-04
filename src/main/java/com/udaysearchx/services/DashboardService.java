package com.udaysearchx.services;

import com.udaysearchx.dao.DashboardDAO;
import com.udaysearchx.dao.impl.BookmarkDAOImpl;
import com.udaysearchx.dao.impl.DashboardDAOImpl;
import com.udaysearchx.dao.impl.DocumentDAOImpl;
import com.udaysearchx.dao.impl.SearchHistoryDAOImpl;
import com.udaysearchx.models.Bookmark;
import com.udaysearchx.models.DashboardStats;
import com.udaysearchx.models.Document;
import com.udaysearchx.models.SearchHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * DashboardService — Aggregates all data required to render the user dashboard.
 *
 * Orchestrates:
 *   DashboardDAO   → aggregate stats (single DB round-trip)
 *   DocumentDAO    → recent uploads widget
 *   BookmarkDAO    → recent bookmarks widget
 *   SearchHistoryDAO → recent searches widget
 */
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private static final int RECENT_DOCS_LIMIT     = 8;
    private static final int RECENT_BOOKMARKS_LIMIT = 5;
    private static final int RECENT_HISTORY_LIMIT   = 10;

    private final DashboardDAO       dashboardDAO;
    private final DocumentDAOImpl    documentDAO;
    private final BookmarkDAOImpl    bookmarkDAO;
    private final SearchHistoryDAOImpl searchHistoryDAO;

    public DashboardService() {
        this.dashboardDAO      = new DashboardDAOImpl();
        this.documentDAO       = new DocumentDAOImpl();
        this.bookmarkDAO       = new BookmarkDAOImpl();
        this.searchHistoryDAO  = new SearchHistoryDAOImpl();
    }

    /**
     * Returns aggregate stats for the stats-card row.
     */
    public DashboardStats getStats(long userId) {
        log.debug("Loading dashboard stats for userId={}", userId);
        return dashboardDAO.getStatsByUserId(userId);
    }

    /**
     * Returns the user's most recently uploaded documents (up to 8).
     */
    public List<Document> getRecentDocuments(long userId) {
        return documentDAO.findRecentByUserId(userId, RECENT_DOCS_LIMIT);
    }

    /**
     * Returns the user's most recently saved bookmarks (up to 5).
     */
    public List<Bookmark> getRecentBookmarks(long userId) {
        return bookmarkDAO.findRecentByUserId(userId, RECENT_BOOKMARKS_LIMIT);
    }

    /**
     * Returns the user's most recent search queries (up to 10).
     */
    public List<SearchHistory> getRecentSearchHistory(long userId) {
        return searchHistoryDAO.findRecentByUserId(userId, RECENT_HISTORY_LIMIT);
    }
}
