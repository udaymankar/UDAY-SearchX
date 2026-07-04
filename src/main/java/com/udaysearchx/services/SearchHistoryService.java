package com.udaysearchx.services;

import com.udaysearchx.dao.SearchHistoryDAO;
import com.udaysearchx.dao.impl.SearchHistoryDAOImpl;
import com.udaysearchx.models.SearchHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * SearchHistoryService — Records search queries and exposes history for the dashboard.
 */
public class SearchHistoryService {

    private static final Logger log = LoggerFactory.getLogger(SearchHistoryService.class);
    private final SearchHistoryDAO searchHistoryDAO;

    public SearchHistoryService() {
        this.searchHistoryDAO = new SearchHistoryDAOImpl();
    }

    /**
     * Logs a completed search query.
     * Called by SearchService after every successful search.
     *
     * @param userId      Authenticated user's ID
     * @param queryText   The raw search keyword
     * @param resultCount Number of results returned
     * @param ipAddress   Client IP for audit purposes
     */
    public void logSearch(long userId, String queryText, int resultCount, String ipAddress) {
        try {
            SearchHistory h = new SearchHistory();
            h.setUserId(userId);
            h.setQueryText(queryText);
            h.setResultCount(resultCount);
            h.setIpAddress(ipAddress);
            searchHistoryDAO.save(h);
        } catch (Exception e) {
            // Non-critical — never let history logging break the search flow
            log.warn("Failed to log search history for userId={}: {}", userId, e.getMessage());
        }
    }

    public List<SearchHistory> getRecentSearchHistory(long userId, int limit) {
        return searchHistoryDAO.findRecentByUserId(userId, limit);
    }

    public List<SearchHistory> getAllSearchHistory(long userId) {
        return searchHistoryDAO.findByUserId(userId);
    }

    public void clearHistory(long userId) {
        searchHistoryDAO.deleteAllByUserId(userId);
        log.info("Search history cleared for userId={}", userId);
    }
}
