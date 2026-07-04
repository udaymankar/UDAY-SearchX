package com.udaysearchx.dao;

import com.udaysearchx.models.SearchQuery;
import com.udaysearchx.models.SearchResult;

import java.util.List;

/**
 * SearchIndexDAO — Data access contract for full-text document search.
 *
 * Strategy (MySQL 8):
 *   - Search keywords in `keywords` table joined via `document_keywords`
 *   - Fallback LIKE search on `documents.title`
 *   - Rank by relevance_score from document_keywords
 *   - Supports: file-type filter, date-range filter, public/private scoping
 *
 * Implementation: dao.impl.SearchIndexDAOImpl
 */
public interface SearchIndexDAO {

    /**
     * Stores extracted keywords for a document into the keywords +
     * document_keywords tables. Called by IndexingService after parsing.
     *
     * @param documentId    ID of the indexed document
     * @param keywords      Space-separated keyword string from the parser
     */
    void upsertIndex(long documentId, String keywords);

    /** Remove all keyword index entries for a document (on delete). */
    void deleteIndex(long documentId);

    /**
     * Execute a ranked, paginated search.
     *
     * Searches:
     *   1. keywords.keyword_text LIKE %q%  (via document_keywords JOIN)
     *   2. documents.title LIKE %q%         (FULLTEXT fallback)
     *
     * Applies optional file-type and date-range filters from SearchQuery.
     * Scopes results to user's own docs OR publicly shared docs.
     *
     * @param query  SearchQuery with keyword, filters, page, pageSize
     * @param userId Authenticated user's ID for scope filtering
     * @return Ranked, paginated list of SearchResult objects
     */
    List<SearchResult> search(SearchQuery query, long userId);

    /**
     * Returns the total matching row count for the same query (for pagination).
     *
     * @param query  Same SearchQuery used in search()
     * @param userId Same userId used in search()
     */
    int countResults(SearchQuery query, long userId);
}
