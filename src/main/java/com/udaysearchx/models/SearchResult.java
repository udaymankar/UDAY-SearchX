package com.udaysearchx.models;

import java.time.LocalDateTime;

/**
 * SearchResult — One ranked document result from the search engine.
 * Populated by SearchIndexDAOImpl via JOIN across documents, keywords,
 * document_keywords, and users tables.
 */
public class SearchResult {

    private Long          documentId;
    private String        title;
    private String        originalFilename;
    private String        fileType;
    private long          fileSize;
    private String        status;
    private boolean       isPublic;
    private double        relevanceScore;   // From document_keywords.relevance_score
    private String        snippet;          // Matched keyword context for display
    private LocalDateTime uploadDate;
    private String        uploaderUsername;

    public SearchResult() {}

    // ── Getters & Setters ──────────────────────────────────────────

    public Long          getDocumentId()                        { return documentId; }
    public void          setDocumentId(Long v)                  { this.documentId = v; }

    public String        getTitle()                             { return title; }
    public void          setTitle(String v)                     { this.title = v; }

    public String        getOriginalFilename()                  { return originalFilename; }
    public void          setOriginalFilename(String v)          { this.originalFilename = v; }

    public String        getFileType()                          { return fileType; }
    public void          setFileType(String v)                  { this.fileType = v; }

    public long          getFileSize()                          { return fileSize; }
    public void          setFileSize(long v)                    { this.fileSize = v; }

    public String        getStatus()                            { return status; }
    public void          setStatus(String v)                    { this.status = v; }

    public boolean       isPublic()                             { return isPublic; }
    public void          setPublic(boolean v)                   { this.isPublic = v; }

    public double        getRelevanceScore()                    { return relevanceScore; }
    public void          setRelevanceScore(double v)            { this.relevanceScore = v; }

    public String        getSnippet()                           { return snippet; }
    public void          setSnippet(String v)                   { this.snippet = v; }

    public LocalDateTime getUploadDate()                        { return uploadDate; }
    public void          setUploadDate(LocalDateTime v)         { this.uploadDate = v; }

    public String        getUploaderUsername()                  { return uploaderUsername; }
    public void          setUploaderUsername(String v)          { this.uploaderUsername = v; }

    // ── Convenience helpers ────────────────────────────────────────

    /** File size in KB (rounded). */
    public long getFileSizeKb() { return fileSize / 1024; }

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

    /** Relevance as 0–100 integer (for UI progress bars). */
    public int getRelevancePercent() {
        return (int) Math.min(100, Math.round(relevanceScore * 100));
    }
}
