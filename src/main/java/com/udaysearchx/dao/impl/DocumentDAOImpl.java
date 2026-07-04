package com.udaysearchx.dao.impl;

import com.udaysearchx.config.DBConnectionPool;
import com.udaysearchx.dao.DocumentDAO;
import com.udaysearchx.models.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DocumentDAOImpl — JDBC implementation of DocumentDAO.
 * Phase 7: findByUserId, findAll, countByUserId implemented for dashboard.
 * Remaining methods (save, update, delete) implemented in Phase 8.
 */
public class DocumentDAOImpl implements DocumentDAO {

    private static final Logger log = LoggerFactory.getLogger(DocumentDAOImpl.class);

    // ── SQL Constants ──────────────────────────────────────────────

    private static final String SQL_INSERT =
        "INSERT INTO documents (user_id, title, original_filename, stored_filename, " +
        "file_type, file_size, upload_path, status, is_public) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_FIND_BY_ID =
        "SELECT * FROM documents WHERE document_id = ?";

    private static final String SQL_FIND_BY_USER =
        "SELECT * FROM documents WHERE user_id = ? ORDER BY upload_date DESC";

    private static final String SQL_FIND_RECENT_BY_USER =
        "SELECT * FROM documents WHERE user_id = ? ORDER BY upload_date DESC LIMIT ?";

    private static final String SQL_FIND_ALL =
        "SELECT * FROM documents ORDER BY upload_date DESC";

    private static final String SQL_UPDATE =
        "UPDATE documents SET title = ?, status = ?, is_public = ?, updated_at = NOW() " +
        "WHERE document_id = ?";

    private static final String SQL_UPDATE_STATUS =
        "UPDATE documents SET status = ?, updated_at = NOW() WHERE document_id = ?";

    private static final String SQL_DELETE =
        "DELETE FROM documents WHERE document_id = ?";

    private static final String SQL_COUNT_BY_USER =
        "SELECT COUNT(*) FROM documents WHERE user_id = ?";

    // ── Phase 7 — Methods required by DashboardService ────────────

    @Override
    public Optional<Document> findById(long id) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            log.error("Failed to find document id={}", id, e);
            throw new RuntimeException("Database error finding document.", e);
        }
    }

    @Override
    public List<Document> findByUserId(long userId) {
        List<Document> list = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_USER)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to find documents for userId={}", userId, e);
            throw new RuntimeException("Database error fetching documents.", e);
        }
        return list;
    }

    /**
     * Returns the most recent N documents for a user — used by dashboard widget.
     */
    public List<Document> findRecentByUserId(long userId, int limit) {
        List<Document> list = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_RECENT_BY_USER)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            log.error("Failed to find recent documents for userId={}", userId, e);
            throw new RuntimeException("Database error fetching recent documents.", e);
        }
        return list;
    }

    @Override
    public List<Document> findAll() {
        List<Document> list = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            log.error("Failed to find all documents", e);
            throw new RuntimeException("Database error fetching all documents.", e);
        }
        return list;
    }

    @Override
    public int countByUserId(long userId) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COUNT_BY_USER)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            log.error("Failed to count documents for userId={}", userId, e);
            throw new RuntimeException("Database error counting documents.", e);
        }
    }

    @Override
    public boolean updateStatus(long documentId, String status) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {
            ps.setString(1, status);
            ps.setLong(2, documentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Failed to update status for documentId={}", documentId, e);
            throw new RuntimeException("Database error updating document status.", e);
        }
    }

    // ── Phase 8 — Document Upload ─────────────────────────────────

    @Override
    public long save(Document document) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT,
                                       Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, document.getUserId());
            ps.setString(2, document.getTitle());
            ps.setString(3, document.getOriginalName());
            ps.setString(4, document.getFilename());
            ps.setString(5, document.getFileType());
            ps.setLong(6, document.getFileSize());
            ps.setString(7, document.getUploadPath());
            ps.setString(8, document.getStatus() != null ? document.getStatus() : "PENDING");
            ps.setBoolean(9, false); // is_public defaults to private
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    document.setId(id);
                    log.info("Saved document id={} name='{}'", id, document.getOriginalName());
                    return id;
                }
            }
            throw new RuntimeException("Document insert returned no generated key.");

        } catch (SQLException e) {
            log.error("Failed to save document '{}'", document.getOriginalName(), e);
            throw new RuntimeException("Database error saving document.", e);
        }
    }

    @Override
    public boolean update(Document document) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, document.getTitle());
            ps.setString(2, document.getStatus());
            ps.setBoolean(3, false);
            ps.setLong(4, document.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Failed to update document id={}", document.getId(), e);
            throw new RuntimeException("Database error updating document.", e);
        }
    }

    @Override
    public boolean delete(long id) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, id);
            boolean deleted = ps.executeUpdate() > 0;
            if (deleted) log.info("Deleted document id={}", id);
            return deleted;
        } catch (SQLException e) {
            log.error("Failed to delete document id={}", id, e);
            throw new RuntimeException("Database error deleting document.", e);
        }
    }

    // ── Private helper ────────────────────────────────────────────

    private Document mapRow(ResultSet rs) throws SQLException {
        Document d = new Document();
        d.setId(rs.getLong("document_id"));
        d.setUserId(rs.getLong("user_id"));
        d.setTitle(rs.getString("title"));
        d.setOriginalName(rs.getString("original_filename"));
        d.setFilename(rs.getString("stored_filename"));
        d.setFileType(rs.getString("file_type"));
        d.setFileSize(rs.getLong("file_size"));
        d.setUploadPath(rs.getString("upload_path"));
        d.setStatus(rs.getString("status"));

        Timestamp uploadDate = rs.getTimestamp("upload_date");
        if (uploadDate != null) d.setUploadDate(uploadDate.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) d.setUpdatedAt(updatedAt.toLocalDateTime());
        return d;
    }
}
