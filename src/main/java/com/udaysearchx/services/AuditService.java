package com.udaysearchx.services;

import com.udaysearchx.dao.AuditLogDAO;
import com.udaysearchx.dao.impl.AuditLogDAOImpl;
import com.udaysearchx.models.AuditLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AuditService — Logs user actions and exposes audit history for dashboards.
 *
 * Phase 5 — Dashboard & Audit
 */
public class AuditService {

    private final AuditLogDAO auditLogDAO;

    public AuditService() {
        this.auditLogDAO = new AuditLogDAOImpl();
    }

    public void logSearch(long userId, String keyword, int resultCount, String ipAddress) {
        // TODO: Phase 5 — build AuditLog with action=SEARCH, save via DAO
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    public void logUpload(long userId, long documentId, String ipAddress) {
        // TODO: Phase 5 — build AuditLog with action=UPLOAD, save via DAO
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    public void logLogin(long userId, String ipAddress) {
        // TODO: Phase 5 — build AuditLog with action=LOGIN, save via DAO
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    public void logDelete(long userId, long documentId, String ipAddress) {
        // TODO: Phase 5 — build AuditLog with action=DELETE, save via DAO
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    public List<AuditLog> getUserHistory(long userId) {
        // TODO: Phase 5
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }

    public List<AuditLog> getAllLogs(int limit) {
        // TODO: Phase 5 — Admin view
        throw new UnsupportedOperationException("Phase 5 — Not yet implemented");
    }
}
