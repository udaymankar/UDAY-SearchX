package com.udaysearchx.services;

import com.udaysearchx.config.AppConfig;
import com.udaysearchx.dao.DocumentDAO;
import com.udaysearchx.dao.impl.DocumentDAOImpl;
import com.udaysearchx.models.Document;
import com.udaysearchx.utils.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * DocumentService — Business logic for document upload, retrieval, and deletion.
 *
 * Upload flow:
 *   1. Validate MIME type, extension, file size → throw IllegalArgumentException on failure
 *   2. Save file to disk via FileUtil (UUID-renamed)
 *   3. Build Document record, set status = PENDING
 *   4. Persist to DB via DocumentDAO.save()
 *   5. Schedule background indexing via IndexingService (non-blocking)
 *   6. Return saved Document to controller
 */
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

    private final DocumentDAO     documentDAO;
    private final IndexingService indexingService;

    public DocumentService() {
        this.documentDAO     = new DocumentDAOImpl();
        this.indexingService = new IndexingService();
    }

    // ── Upload ────────────────────────────────────────────────────

    /**
     * Handles a complete document upload pipeline.
     *
     * @param inputStream   Raw file bytes from multipart/form-data
     * @param originalName  Filename as submitted by the browser
     * @param mimeType      MIME type detected/reported by the browser
     * @param fileSize      Byte count from the multipart Part
     * @param userId        Authenticated uploader's user ID
     * @param uploadDir     Target directory (from application.properties)
     * @return Fully persisted Document with generated ID
     * @throws IllegalArgumentException if validation fails (propagated to controller)
     */
    public Document uploadDocument(InputStream inputStream,
                                   String originalName,
                                   String mimeType,
                                   long fileSize,
                                   long userId,
                                   String uploadDir) {

        // ── 1. Validation ──────────────────────────────────────────
        String safeName = FileUtil.sanitiseFilename(originalName);
        FileUtil.validateMimeType(mimeType);
        FileUtil.validateExtension(safeName);
        FileUtil.validateSize(fileSize);

        log.info("Uploading '{}' ({} bytes) for userId={}", safeName, fileSize, userId);

        // ── 2. Save to disk ───────────────────────────────────────
        FileUtil.StoredFile stored;
        try {
            stored = FileUtil.saveFile(inputStream, safeName, uploadDir);
        } catch (Exception e) {
            log.error("File storage failed for '{}'", safeName, e);
            throw new RuntimeException("Failed to store the file. Please try again.");
        }

        // ── 3. Build Document record ──────────────────────────────
        Document doc = new Document();
        doc.setUserId(userId);
        doc.setTitle(FileUtil.deriveTitle(safeName));
        doc.setOriginalName(safeName);
        doc.setFilename(stored.storedName());
        doc.setFileType(mimeType);
        doc.setFileSize(stored.bytesWritten());
        doc.setUploadPath(stored.absolutePath());
        doc.setStatus("PENDING");

        // ── 4. Persist to DB ──────────────────────────────────────
        try {
            documentDAO.save(doc);
        } catch (Exception e) {
            // Roll back the disk file if DB insert fails
            FileUtil.deleteFile(stored.absolutePath());
            log.error("DB save failed; deleted disk file '{}'", stored.storedName(), e);
            throw new RuntimeException("Failed to save document to database.");
        }

        // ── 5. Schedule background indexing ──────────────────────
        indexingService.scheduleIndexing(doc.getId(), stored.absolutePath());

        log.info("Upload complete: documentId={} storedAs='{}'",
                 doc.getId(), stored.storedName());
        return doc;
    }

    // ── Read ──────────────────────────────────────────────────────

    public Optional<Document> findById(long id) {
        return documentDAO.findById(id);
    }

    /**
     * Finds a document by ID and verifies ownership.
     * Returns empty if the document does not belong to the requesting user.
     */
    public Optional<Document> findByIdForUser(long id, long userId) {
        return documentDAO.findById(id)
               .filter(d -> d.getUserId().equals(userId));
    }

    public List<Document> getDocumentsByUser(long userId) {
        return documentDAO.findByUserId(userId);
    }

    public List<Document> getAllDocuments() {
        return documentDAO.findAll();
    }

    // ── Delete ────────────────────────────────────────────────────

    /**
     * Deletes a document if the requesting user owns it.
     * Removes: keyword index → disk file → DB record (in safe order).
     *
     * @return true if deleted, false if document not found or not owned
     */
    public boolean deleteDocument(long documentId, long requestingUserId) {
        Optional<Document> opt = documentDAO.findById(documentId);
        if (opt.isEmpty()) {
            log.warn("Delete requested for non-existent documentId={}", documentId);
            return false;
        }

        Document doc = opt.get();
        if (!doc.getUserId().equals(requestingUserId)) {
            log.warn("Ownership mismatch: userId={} tried to delete documentId={} owned by userId={}",
                     requestingUserId, documentId, doc.getUserId());
            return false;
        }

        // 1. Remove search index entries
        indexingService.removeIndex(documentId);

        // 2. Delete physical file (non-critical — log and continue)
        FileUtil.deleteFile(doc.getUploadPath());

        // 3. Delete DB record
        boolean deleted = documentDAO.delete(documentId);
        if (deleted) {
            log.info("Document deleted: id={} name='{}'", documentId, doc.getOriginalName());
        }
        return deleted;
    }
}
