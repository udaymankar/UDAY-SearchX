package com.udaysearchx.dao.impl;

import com.udaysearchx.config.DBConnectionPool;
import com.udaysearchx.dao.DashboardDAO;
import com.udaysearchx.models.DashboardStats;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DashboardDAOImpl — Aggregate stats queries for the dashboard.
 * Uses a single connection with multiple sequential queries for efficiency.
 */
public class DashboardDAOImpl implements DashboardDAO {

    private static final Logger log = LoggerFactory.getLogger(DashboardDAOImpl.class);

    private static final String SQL_TOTAL_DOCS =
        "SELECT COUNT(*) FROM documents WHERE user_id = ?";

    private static final String SQL_INDEXED_DOCS =
        "SELECT COUNT(*) FROM documents WHERE user_id = ? AND status = 'INDEXED'";

    private static final String SQL_TOTAL_SEARCHES =
        "SELECT COUNT(*) FROM search_history WHERE user_id = ?";

    private static final String SQL_TOTAL_BOOKMARKS =
        "SELECT COUNT(*) FROM bookmarks WHERE user_id = ?";

    private static final String SQL_TOTAL_STORAGE =
        "SELECT COALESCE(SUM(file_size), 0) FROM documents WHERE user_id = ?";

    @Override
    public DashboardStats getStatsByUserId(long userId) {
        DashboardStats stats = new DashboardStats();

        try (Connection conn = DBConnectionPool.getConnection()) {

            stats.setTotalDocuments(  queryCount(conn, SQL_TOTAL_DOCS,      userId));
            stats.setIndexedDocuments(queryCount(conn, SQL_INDEXED_DOCS,    userId));
            stats.setTotalSearches(   queryCount(conn, SQL_TOTAL_SEARCHES,  userId));
            stats.setTotalBookmarks(  queryCount(conn, SQL_TOTAL_BOOKMARKS, userId));
            stats.setTotalStorageBytes(queryLong(conn, SQL_TOTAL_STORAGE,   userId));

        } catch (SQLException e) {
            log.error("Failed to load dashboard stats for userId={}", userId, e);
            throw new RuntimeException("Database error loading dashboard stats.", e);
        }

        return stats;
    }

    // ── Private helpers ───────────────────────────────────────────

    private int queryCount(Connection conn, String sql, long userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private long queryLong(Connection conn, String sql, long userId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        }
    }
}
