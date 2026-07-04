package com.udaysearchx.dao.impl;

import com.udaysearchx.config.DBConnectionPool;
import com.udaysearchx.dao.SearchIndexDAO;
import com.udaysearchx.models.SearchQuery;
import com.udaysearchx.models.SearchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SearchIndexDAOImpl — MySQL 8 JDBC implementation of SearchIndexDAO.
 *
 * Search strategy:
 *   Queries documents ranked by relevance_score from document_keywords,
 *   matching either an indexed keyword OR the document title via LIKE.
 *   Optional filters: file_type, date range (upload_date).
 *   Scope: user's own docs OR documents marked is_public = 1.
 *
 * Dynamic SQL: WHERE clause built safely with lists of parameters —
 *   NO string concatenation of user input into SQL.
 */
public class SearchIndexDAOImpl implements SearchIndexDAO {

    private static final Logger log = LoggerFactory.getLogger(SearchIndexDAOImpl.class);

    // ── upsertIndex ───────────────────────────────────────────────

    /**
     * Inserts new keywords and links them to the document.
     * Called by IndexingService after document parsing.
     * Each whitespace-separated token becomes one keyword entry.
     */
    @Override
    public void upsertIndex(long documentId, String keywords) {
        if (keywords == null || keywords.isBlank()) return;

        String insertKeyword   = "INSERT IGNORE INTO keywords (keyword_text) VALUES (?)";
        String getKeywordId    = "SELECT keyword_id FROM keywords WHERE keyword_text = ?";
        String insertDocKeyword =
            "INSERT INTO document_keywords (document_id, keyword_id, frequency) " +
            "VALUES (?, ?, 1) " +
            "ON DUPLICATE KEY UPDATE frequency = frequency + 1";

        String[] tokens = keywords.toLowerCase().trim().split("\\s+");

        try (Connection conn = DBConnectionPool.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (String token : tokens) {
                    if (token.length() < 2) continue;  // skip single-char tokens

                    // 1. Insert keyword (idempotent)
                    try (PreparedStatement ps = conn.prepareStatement(insertKeyword)) {
                        ps.setString(1, token);
                        ps.executeUpdate();
                    }

                    // 2. Get keyword_id
                    long keywordId;
                    try (PreparedStatement ps = conn.prepareStatement(getKeywordId)) {
                        ps.setString(1, token);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) continue;
                            keywordId = rs.getLong(1);
                        }
                    }

                    // 3. Link document ↔ keyword
                    try (PreparedStatement ps = conn.prepareStatement(insertDocKeyword)) {
                        ps.setLong(1, documentId);
                        ps.setLong(2, keywordId);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                log.debug("Indexed {} tokens for documentId={}", tokens.length, documentId);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            log.error("Failed to upsert index for documentId={}", documentId, e);
            throw new RuntimeException("Database error while indexing document.", e);
        }
    }

    // ── deleteIndex ───────────────────────────────────────────────

    @Override
    public void deleteIndex(long documentId) {
        String sql = "DELETE FROM document_keywords WHERE document_id = ?";
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, documentId);
            int rows = ps.executeUpdate();
            log.info("Deleted {} keyword index entries for documentId={}", rows, documentId);
        } catch (SQLException e) {
            log.error("Failed to delete index for documentId={}", documentId, e);
            throw new RuntimeException("Database error deleting document index.", e);
        }
    }

    // ── search ────────────────────────────────────────────────────

    @Override
    public List<SearchResult> search(SearchQuery query, long userId) {

        SqlBundle bundle = buildSearchSql(query, userId,
            /*isCount=*/false);

        List<SearchResult> results = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(bundle.sql)) {

            bindParams(ps, bundle, query, userId, /*isCount=*/false);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) results.add(mapRow(rs));
            }

        } catch (SQLException e) {
            log.error("Search query failed for keyword='{}'", query.getKeyword(), e);
            throw new RuntimeException("Database error during search.", e);
        }

        log.debug("Search '{}' → {} results (page {})",
                  query.getKeyword(), results.size(), query.getPage());
        return results;
    }

    // ── countResults ──────────────────────────────────────────────

    @Override
    public int countResults(SearchQuery query, long userId) {

        SqlBundle bundle = buildSearchSql(query, userId, /*isCount=*/true);

        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(bundle.sql)) {

            bindParams(ps, bundle, query, userId, /*isCount=*/true);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }

        } catch (SQLException e) {
            log.error("countResults failed for keyword='{}'", query.getKeyword(), e);
            throw new RuntimeException("Database error counting search results.", e);
        }
    }

    // ── SQL builder ───────────────────────────────────────────────

    /**
     * Builds the SELECT or COUNT SQL dynamically.
     * User input is NEVER concatenated — only ? placeholders are added.
     */
    private SqlBundle buildSearchSql(SearchQuery query, long userId, boolean isCount) {

        StringBuilder sql = new StringBuilder();
        List<Object>  params = new ArrayList<>();

        if (isCount) {
            sql.append(
                "SELECT COUNT(DISTINCT d.document_id) " +
                "FROM documents d " +
                "LEFT JOIN document_keywords dk ON dk.document_id = d.document_id " +
                "LEFT JOIN keywords k ON k.keyword_id = dk.keyword_id " +
                "LEFT JOIN users u ON u.user_id = d.user_id " +
                "WHERE (d.user_id = ? OR d.is_public = 1) "
            );
        } else {
            sql.append(
                "SELECT d.document_id, d.title, d.original_filename, d.file_type, " +
                "       d.file_size, d.status, d.is_public, d.upload_date, " +
                "       u.username AS uploader_username, " +
                "       COALESCE(MAX(dk.relevance_score), 0.000001) AS relevance_score, " +
                "       GROUP_CONCAT(DISTINCT k.keyword_text ORDER BY dk.relevance_score DESC " +
                "                   SEPARATOR ', ') AS matched_keywords " +
                "FROM documents d " +
                "LEFT JOIN document_keywords dk ON dk.document_id = d.document_id " +
                "LEFT JOIN keywords k ON k.keyword_id = dk.keyword_id " +
                "LEFT JOIN users u ON u.user_id = d.user_id " +
                "WHERE (d.user_id = ? OR d.is_public = 1) "
            );
        }
        params.add(userId);   // param 1: scope filter

        // ── Keyword filter ─────────────────────────────────────────
        String kw = query.getKeyword();
        if (kw != null && !kw.isBlank()) {
            String pattern = "%" + kw.trim().toLowerCase() + "%";
            sql.append("AND (LOWER(d.title) LIKE ? OR LOWER(k.keyword_text) LIKE ?) ");
            params.add(pattern);   // param for title LIKE
            params.add(pattern);   // param for keyword LIKE
        }

        // ── File-type filter ───────────────────────────────────────
        String ft = query.getFileType();
        if (ft != null && !ft.isBlank()) {
            sql.append("AND d.file_type = ? ");
            params.add(ft.trim());
        }

        // ── Date-from filter ───────────────────────────────────────
        String dateFrom = query.getDateFrom();
        if (dateFrom != null && !dateFrom.isBlank()) {
            sql.append("AND d.upload_date >= ? ");
            params.add(dateFrom.trim());
        }

        // ── Date-to filter ─────────────────────────────────────────
        String dateTo = query.getDateTo();
        if (dateTo != null && !dateTo.isBlank()) {
            sql.append("AND d.upload_date <= ? ");
            params.add(dateTo.trim() + " 23:59:59");
        }

        if (!isCount) {
            sql.append(
                "GROUP BY d.document_id, d.title, d.original_filename, d.file_type, " +
                "         d.file_size, d.status, d.is_public, d.upload_date, u.username " +
                "ORDER BY relevance_score DESC, d.upload_date DESC " +
                "LIMIT ? OFFSET ?"
            );
            params.add(query.getPageSize());
            params.add(query.getOffset());
        }

        return new SqlBundle(sql.toString(), params);
    }

    private void bindParams(PreparedStatement ps, SqlBundle bundle,
                            SearchQuery query, long userId, boolean isCount)
            throws SQLException {
        int i = 1;
        for (Object p : bundle.params) {
            if (p instanceof Integer)  ps.setInt(i, (Integer) p);
            else if (p instanceof Long) ps.setLong(i, (Long) p);
            else                        ps.setString(i, (String) p);
            i++;
        }
    }

    // ── Row mapper ────────────────────────────────────────────────

    private SearchResult mapRow(ResultSet rs) throws SQLException {
        SearchResult r = new SearchResult();
        r.setDocumentId(rs.getLong("document_id"));
        r.setTitle(rs.getString("title"));
        r.setOriginalFilename(rs.getString("original_filename"));
        r.setFileType(rs.getString("file_type"));
        r.setFileSize(rs.getLong("file_size"));
        r.setStatus(rs.getString("status"));
        r.setPublic(rs.getBoolean("is_public"));
        r.setRelevanceScore(rs.getDouble("relevance_score"));
        r.setUploaderUsername(rs.getString("uploader_username"));

        // Use matched keywords as snippet
        String matchedKeywords = rs.getString("matched_keywords");
        r.setSnippet(matchedKeywords != null ? matchedKeywords : "");

        Timestamp uploadDate = rs.getTimestamp("upload_date");
        if (uploadDate != null) r.setUploadDate(uploadDate.toLocalDateTime());
        return r;
    }

    // ── Inner helper ──────────────────────────────────────────────

    private record SqlBundle(String sql, List<Object> params) {}
}
