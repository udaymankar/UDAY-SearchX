package com.udaysearchx.models;

import java.time.LocalDateTime;

/**
 * Document — Domain model representing an uploaded document.
 * Status values: PENDING | INDEXED | FAILED
 *
 * Phase 2 — Document Management
 */
public class Document {

    private Long          id;
    private Long          userId;
    private String        title;           // Display title
    private String        filename;        // UUID-based stored name
    private String        originalName;    // User's original filename
    private String        fileType;        // MIME type
    private long          fileSize;        // bytes
    private String        uploadPath;      // Absolute path on disk
    private String        status;          // PENDING | INDEXED | FAILED
    private LocalDateTime uploadDate;
    private LocalDateTime updatedAt;

    public Document() {}

    // ── Getters & Setters ─────────────────────────────────────
    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }

    public Long getUserId()                      { return userId; }
    public void setUserId(Long userId)           { this.userId = userId; }

    public String getTitle()                     { return title; }
    public void setTitle(String title)           { this.title = title; }

    public String getFilename()                  { return filename; }
    public void setFilename(String filename)     { this.filename = filename; }

    public String getOriginalName()                          { return originalName; }
    public void setOriginalName(String originalName)         { this.originalName = originalName; }

    public String getFileType()                  { return fileType; }
    public void setFileType(String fileType)     { this.fileType = fileType; }

    public long getFileSize()                    { return fileSize; }
    public void setFileSize(long fileSize)       { this.fileSize = fileSize; }

    public String getUploadPath()                        { return uploadPath; }
    public void setUploadPath(String uploadPath)         { this.uploadPath = uploadPath; }

    public String getStatus()                    { return status; }
    public void setStatus(String status)         { this.status = status; }

    public LocalDateTime getUploadDate()                         { return uploadDate; }
    public void setUploadDate(LocalDateTime uploadDate)          { this.uploadDate = uploadDate; }

    public LocalDateTime getUpdatedAt()                          { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)            { this.updatedAt = updatedAt; }

    /** File size in KB (rounded). Used by JSPs. */
    public long getFileSizeKb() { return Math.max(1, fileSize / 1024); }

    /** Short extension label for badges. */
    public String getFileExtension() {
        if (fileType == null) return "FILE";
        return switch (fileType) {
            case "application/pdf"   -> "PDF";
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "DOCX";
            case "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"       -> "XLSX";
            case "application/vnd.ms-excel" -> "XLS";
            case "text/plain"        -> "TXT";
            default                  -> "FILE";
        };
    }

    @Override
    public String toString() {
        return "Document{id=" + id + ", originalName='" + originalName + "', status='" + status + "'}";
    }
}
