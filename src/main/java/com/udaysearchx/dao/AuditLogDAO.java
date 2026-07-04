package com.udaysearchx.dao;

import com.udaysearchx.models.AuditLog;

import java.util.List;

/**
 * AuditLogDAO — Data Access interface for the audit_log table.
 * Concrete implementation: dao.impl.AuditLogDAOImpl
 *
 * Phase 5 — Dashboard & Audit
 */
public interface AuditLogDAO {

    /** Persist an audit entry. */
    void save(AuditLog log);

    /** All logs for a specific user. */
    List<AuditLog> findByUserId(long userId);

    /** All logs (admin view), with optional limit. */
    List<AuditLog> findAll(int limit);

    /** All logs for a specific action type (e.g. "SEARCH"). */
    List<AuditLog> findByAction(String action);
}
