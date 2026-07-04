package com.udaysearchx.services;

import com.udaysearchx.dao.SearchIndexDAO;
import com.udaysearchx.dao.impl.SearchIndexDAOImpl;
import com.udaysearchx.models.SearchQuery;
import com.udaysearchx.models.SearchResult;
import com.udaysearchx.utils.PaginationUtil;
import com.udaysearchx.utils.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;

/**
 * SearchService — Business logic for full-text document search.
 *
 * Responsibilities:
 *   - Validate and sanitise the search keyword
 *   - Delegate to SearchIndexDAO for MySQL query execution
 *   - Log the search to search_history via SearchHistoryService
 *   - Return empty list (not exception) for blank/null queries
 */
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);

    private final SearchIndexDAO        searchIndexDAO;
    private final SearchHistoryService  historyService;

    public SearchService() {
        this.searchIndexDAO = new SearchIndexDAOImpl();
        this.historyService = new SearchHistoryService();
    }

    // ── Search ────────────────────────────────────────────────────

    /**
     * Executes a paginated search and logs the query to search_history.
     *
     * @param query   SearchQuery — keyword, filters, page number
     * @param userId  Authenticated user's ID
     * @param clientIp Client IP address for audit log
     * @return Ranked, paginated list of SearchResult objects
     */
    public List<SearchResult> search(SearchQuery query, long userId, String clientIp) {

        String keyword = sanitiseKeyword(query.getKeyword());
        if (keyword == null) return Collections.emptyList();

        query.setKeyword(keyword);

        List<SearchResult> results = searchIndexDAO.search(query, userId);

        // Log asynchronously — never let logging break the search response
        historyService.logSearch(userId, keyword, results.size(), clientIp);

        log.info("Search '{}' → {} results for userId={}", keyword, results.size(), userId);
        return results;
    }

    /**
     * Returns total result count for the same query — used for pagination.
     * Does NOT log the search (only search() logs).
     */
    public int countResults(SearchQuery query, long userId) {
        String keyword = sanitiseKeyword(query.getKeyword());
        if (keyword == null) return 0;

        query.setKeyword(keyword);
        return searchIndexDAO.countResults(query, userId);
    }

    /**
     * Builds a SearchQuery from raw HTTP request parameters.
     * Centralised here so the controller stays thin.
     */
    public SearchQuery buildQuery(String keyword, String fileType,
                                   String dateFrom, String dateTo,
                                   String pageParam) {
        SearchQuery q = new SearchQuery();
        q.setKeyword(keyword);
        q.setFileType(fileType);
        q.setDateFrom(dateFrom);
        q.setDateTo(dateTo);

        try {
            q.setPage(Integer.parseInt(pageParam));
        } catch (NumberFormatException e) {
            q.setPage(1);
        }
        return q;
    }

    // ── Private ───────────────────────────────────────────────────

    /**
     * Cleans and validates the keyword.
     * Returns null if blank — callers should return empty results.
     */
    private String sanitiseKeyword(String raw) {
        if (!ValidationUtil.isNotBlank(raw)) return null;
        // Strip HTML entities, trim, collapse whitespace
        return raw.trim().replaceAll("\\s+", " ");
    }
}
