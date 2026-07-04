package com.udaysearchx.dao.impl;

import com.udaysearchx.config.DBConnectionPool;
import com.udaysearchx.dao.SearchHistoryDAO;
import com.udaysearchx.models.SearchHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SearchHistoryDAOImpl — JDBC implementation of SearchHistoryDAO.
 */
public class SearchHistoryDAOImpl implements SearchHistoryDAO {

    private static final Logger log = LoggerFactory.getLogger(SearchHistoryDAOImpl.class);

    private static final String SQL_INSERT =
        "INSERT INTO search_history (user_id, query_text, result_count, ip_address) " +
        "VALUES (?, ?, ?, ?)";

    private static final String SQL_FIND_BY_USER =
        "SELECT * FROM search_history WHERE user_id = ? ORDER BY search_date DESC";

    private static final String SQL_FIND_RECENT =
        "SELECT * FROM search_history WHERE user_id = ? ORDER BY search_date DESC LIMIT ?";

    private static final String SQL_COUNT =
        "SELECT COUNT(*) FROM search_history WHERE user_id = ?";

    private static final String SQL_DELETE_ALL =
        "DELETE FROM search_history WHERE user_id = ?";

    @Override
    public long save(SearchHistory history) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT,
                                       Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, history.getUserId());
            ps.setString(2, history.getQueryText());
            ps.setInt(3, history.getResultCount());
            ps.setString(4, history.getIpAddress());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    history.setSearchId(id);
                    return id;
                }
            }
            throw new RuntimeException("SearchHistory insert returned no generated key.");

        } catch (SQLException e) {
            log.error("Failed to save search history for userId={}", history.getUserId(), e);
            throw new RuntimeException("Database error saving search history.", e);
        }
    }

    @Override
    public List<SearchHistory> findByUserId(long userId) {
        List<SearchHistory> list = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_USER)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to fetch search history for userId={}", userId, e);
            throw new RuntimeException("Database error fetching search history.", e);
        }
        return list;
    }

    @Override
    public List<SearchHistory> findRecentByUserId(long userId, int limit) {
        List<SearchHistory> list = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_RECENT)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to fetch recent search history for userId={}", userId, e);
            throw new RuntimeException("Database error fetching recent searches.", e);
        }
        return list;
    }

    @Override
    public int countByUserId(long userId) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            log.error("Failed to count searches for userId={}", userId, e);
            throw new RuntimeException("Database error counting searches.", e);
        }
    }

    @Override
    public void deleteAllByUserId(long userId) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE_ALL)) {
            ps.setLong(1, userId);
            int rows = ps.executeUpdate();
            log.info("Cleared {} search history entries for userId={}", rows, userId);
        } catch (SQLException e) {
            log.error("Failed to delete search history for userId={}", userId, e);
            throw new RuntimeException("Database error clearing search history.", e);
        }
    }

    // ── Private helper ────────────────────────────────────────────

    private SearchHistory mapRow(ResultSet rs) throws SQLException {
        SearchHistory h = new SearchHistory();
        h.setSearchId(rs.getLong("search_id"));
        h.setUserId(rs.getLong("user_id"));
        h.setQueryText(rs.getString("query_text"));
        h.setResultCount(rs.getInt("result_count"));
        h.setFiltersApplied(rs.getString("filters_applied"));
        h.setIpAddress(rs.getString("ip_address"));

        Timestamp ts = rs.getTimestamp("search_date");
        if (ts != null) h.setSearchDate(ts.toLocalDateTime());
        return h;
    }
}
