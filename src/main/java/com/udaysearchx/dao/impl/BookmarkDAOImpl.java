package com.udaysearchx.dao.impl;

import com.udaysearchx.config.DBConnectionPool;
import com.udaysearchx.dao.BookmarkDAO;
import com.udaysearchx.models.Bookmark;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * BookmarkDAOImpl — JDBC implementation of BookmarkDAO.
 * All bookmark reads JOIN the documents table to retrieve display fields.
 */
public class BookmarkDAOImpl implements BookmarkDAO {

    private static final Logger log = LoggerFactory.getLogger(BookmarkDAOImpl.class);

    private static final String SQL_INSERT =
        "INSERT INTO bookmarks (user_id, document_id, note) VALUES (?, ?, ?)";

    private static final String SQL_FIND_BY_ID =
        "SELECT b.bookmark_id, b.user_id, b.document_id, b.note, b.created_at, " +
        "       d.title, d.original_filename, d.file_type, d.file_size, d.status " +
        "FROM bookmarks b " +
        "INNER JOIN documents d ON d.document_id = b.document_id " +
        "WHERE b.bookmark_id = ?";

    private static final String SQL_FIND_BY_USER =
        "SELECT b.bookmark_id, b.user_id, b.document_id, b.note, b.created_at, " +
        "       d.title, d.original_filename, d.file_type, d.file_size, d.status " +
        "FROM bookmarks b " +
        "INNER JOIN documents d ON d.document_id = b.document_id " +
        "WHERE b.user_id = ? " +
        "ORDER BY b.created_at DESC";

    private static final String SQL_FIND_RECENT =
        "SELECT b.bookmark_id, b.user_id, b.document_id, b.note, b.created_at, " +
        "       d.title, d.original_filename, d.file_type, d.file_size, d.status " +
        "FROM bookmarks b " +
        "INNER JOIN documents d ON d.document_id = b.document_id " +
        "WHERE b.user_id = ? " +
        "ORDER BY b.created_at DESC LIMIT ?";

    private static final String SQL_DELETE =
        "DELETE FROM bookmarks WHERE bookmark_id = ?";

    private static final String SQL_EXISTS =
        "SELECT 1 FROM bookmarks WHERE user_id = ? AND document_id = ?";

    private static final String SQL_COUNT =
        "SELECT COUNT(*) FROM bookmarks WHERE user_id = ?";

    @Override
    public long save(Bookmark bookmark) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT,
                                       Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, bookmark.getUserId());
            ps.setLong(2, bookmark.getDocumentId());
            ps.setString(3, bookmark.getNote());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    bookmark.setBookmarkId(id);
                    return id;
                }
            }
            throw new RuntimeException("Bookmark insert returned no generated key.");

        } catch (SQLException e) {
            log.error("Failed to save bookmark for userId={}", bookmark.getUserId(), e);
            throw new RuntimeException("Database error saving bookmark.", e);
        }
    }

    @Override
    public Optional<Bookmark> findById(long bookmarkId) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, bookmarkId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            log.error("Failed to find bookmark id={}", bookmarkId, e);
            throw new RuntimeException("Database error finding bookmark.", e);
        }
    }

    @Override
    public List<Bookmark> findByUserId(long userId) {
        List<Bookmark> list = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_USER)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to find bookmarks for userId={}", userId, e);
            throw new RuntimeException("Database error fetching bookmarks.", e);
        }
        return list;
    }

    @Override
    public List<Bookmark> findRecentByUserId(long userId, int limit) {
        List<Bookmark> list = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_RECENT)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to find recent bookmarks for userId={}", userId, e);
            throw new RuntimeException("Database error fetching recent bookmarks.", e);
        }
        return list;
    }

    @Override
    public boolean delete(long bookmarkId) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, bookmarkId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Failed to delete bookmark id={}", bookmarkId, e);
            throw new RuntimeException("Database error deleting bookmark.", e);
        }
    }

    @Override
    public boolean existsByUserAndDocument(long userId, long documentId) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_EXISTS)) {
            ps.setLong(1, userId);
            ps.setLong(2, documentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("Failed to check bookmark existence userId={} docId={}", userId, documentId, e);
            throw new RuntimeException("Database error checking bookmark existence.", e);
        }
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
            log.error("Failed to count bookmarks for userId={}", userId, e);
            throw new RuntimeException("Database error counting bookmarks.", e);
        }
    }

    // ── Private helpers ───────────────────────────────────────────

    private Bookmark mapRow(ResultSet rs) throws SQLException {
        Bookmark b = new Bookmark();
        b.setBookmarkId(rs.getLong("bookmark_id"));
        b.setUserId(rs.getLong("user_id"));
        b.setDocumentId(rs.getLong("document_id"));
        b.setNote(rs.getString("note"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) b.setCreatedAt(createdAt.toLocalDateTime());

        b.setDocumentTitle(rs.getString("title"));
        b.setOriginalFilename(rs.getString("original_filename"));
        b.setFileType(rs.getString("file_type"));
        b.setFileSize(rs.getLong("file_size"));
        b.setStatus(rs.getString("status"));
        return b;
    }
}
