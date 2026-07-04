package com.udaysearchx.dao;

import com.udaysearchx.models.Document;

import java.util.List;
import java.util.Optional;

/**
 * DocumentDAO — Data Access interface for the documents table.
 * Concrete implementation: dao.impl.DocumentDAOImpl
 *
 * Phase 2 — Document Management
 */
public interface DocumentDAO {

    /** Persist a new document; returns the generated ID. */
    long save(Document document);

    /** Find by primary key. */
    Optional<Document> findById(long id);

    /** All documents uploaded by a specific user. */
    List<Document> findByUserId(long userId);

    /** All documents in the system (admin view). */
    List<Document> findAll();

    /** Update document metadata or status. */
    boolean update(Document document);

    /** Update only the indexing status (PENDING → INDEXED | FAILED). */
    boolean updateStatus(long documentId, String status);

    /** Permanently delete a document record. */
    boolean delete(long id);

    /** Count total documents for a user (for dashboard/quota). */
    int countByUserId(long userId);
}
