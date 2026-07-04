package com.udaysearchx.dao;

import com.udaysearchx.models.SearchHistory;

import java.util.List;

/**
 * SearchHistoryDAO — Data access contract for the `search_history` table.
 * Implementation: dao.impl.SearchHistoryDAOImpl
 */
public interface SearchHistoryDAO {

    /** Persist a search query entry. */
    long save(SearchHistory history);

    /**
     * Returns all search history for a user, newest first.
     */
    List<SearchHistory> findByUserId(long userId);

    /**
     * Returns the most recent N search entries for a user.
     * Used for the dashboard search history widget.
     */
    List<SearchHistory> findRecentByUserId(long userId, int limit);

    /** Total search count for a user (used in stats card). */
    int countByUserId(long userId);

    /** Clears all search history for a user. */
    void deleteAllByUserId(long userId);
}
