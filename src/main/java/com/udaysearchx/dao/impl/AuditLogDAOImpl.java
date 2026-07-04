package com.udaysearchx.dao.impl;

import com.udaysearchx.config.DBConnectionPool;
import com.udaysearchx.dao.AuditLogDAO;
import com.udaysearchx.models.AuditLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * AuditLogDAOImpl — JDBC implementation of AuditLogDAO.
 *
 * Phase 5 — Dashboard & Audit
 */
public class AuditLogDAOImpl implements AuditLogDAO {

    @Override
    public void save(AuditLog log) {
        // TODO: Phase 5 — INSERT INTO audit_log (user_id, action, query_text, result_count, document_id, ip_address)
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    @Override
    public List<AuditLog> findByUserId(long userId) {
        // TODO: Phase 5 — SELECT * FROM audit_log WHERE user_id = ? ORDER BY searched_at DESC
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    @Override
    public List<AuditLog> findAll(int limit) {
        // TODO: Phase 5 — SELECT * FROM audit_log ORDER BY searched_at DESC LIMIT ?
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    @Override
    public List<AuditLog> findByAction(String action) {
        // TODO: Phase 5 — SELECT * FROM audit_log WHERE action = ? ORDER BY searched_at DESC
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    // ── Private helper ────────────────────────────────────────

    private AuditLog mapRow(ResultSet rs) throws SQLException {
        // TODO: Phase 5 — Map ResultSet columns → AuditLog fields
        return new AuditLog();
    }
}
