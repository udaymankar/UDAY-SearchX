package com.udaysearchx.models;

import java.time.LocalDateTime;

/**
 * Bookmark — Maps to the `bookmarks` table.
 * Includes denormalized document fields (joined at DAO layer)
 * to avoid a second round-trip when rendering the dashboard list.
 */
public class Bookmark {

    private Long          bookmarkId;
    private Long          userId;
    private Long          documentId;
    private String        note;
    private LocalDateTime createdAt;

    // ── Joined from documents (populated by BookmarkDAOImpl) ──────
    private String documentTitle;
    private String originalFilename;
    private String fileType;
    private long   fileSize;
    private String status;

    public Bookmark() {}

    // ── Getters & Setters ──────────────────────────────────────────

    public Long   getBookmarkId()                       { return bookmarkId; }
    public void   setBookmarkId(Long v)                 { this.bookmarkId = v; }

    public Long   getUserId()                           { return userId; }
    public void   setUserId(Long v)                     { this.userId = v; }

    public Long   getDocumentId()                       { return documentId; }
    public void   setDocumentId(Long v)                 { this.documentId = v; }

    public String getNote()                             { return note; }
    public void   setNote(String v)                     { this.note = v; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void          setCreatedAt(LocalDateTime v)  { this.createdAt = v; }

    // ── Joined document fields ──────────────────────────────────────

    public String getDocumentTitle()                    { return documentTitle; }
    public void   setDocumentTitle(String v)            { this.documentTitle = v; }

    public String getOriginalFilename()                 { return originalFilename; }
    public void   setOriginalFilename(String v)         { this.originalFilename = v; }

    public String getFileType()                         { return fileType; }
    public void   setFileType(String v)                 { this.fileType = v; }

    public long   getFileSize()                         { return fileSize; }
    public void   setFileSize(long v)                   { this.fileSize = v; }

    public String getStatus()                           { return status; }
    public void   setStatus(String v)                   { this.status = v; }

    /** Returns the short file extension from MIME type for badge display. */
    public String getFileExtension() {
        if (fileType == null) return "FILE";
        return switch (fileType) {
            case "application/pdf"  -> "PDF";
            case "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "DOCX";
            case "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"       -> "XLSX";
            case "text/plain"       -> "TXT";
            default                 -> "FILE";
        };
    }
}
