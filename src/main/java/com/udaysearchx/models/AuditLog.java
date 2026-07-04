package com.udaysearchx.models;

import java.time.LocalDateTime;

/**
 * AuditLog — Records user actions: SEARCH, UPLOAD, LOGIN, DELETE, etc.
 *
 * Phase 5 — Dashboard & Audit
 */
public class AuditLog {

    private Long          id;
    private Long          userId;
    private String        action;         // SEARCH | UPLOAD | LOGIN | DELETE | LOGOUT
    private String        queryText;      // populated when action = SEARCH
    private Integer       resultCount;    // populated when action = SEARCH
    private Long          documentId;     // populated when action = UPLOAD | DELETE
    private String        ipAddress;
    private LocalDateTime searchedAt;

    public AuditLog() {}

    // ── Getters & Setters ─────────────────────────────────────
    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }

    public Long getUserId()                      { return userId; }
    public void setUserId(Long userId)           { this.userId = userId; }

    public String getAction()                    { return action; }
    public void setAction(String action)         { this.action = action; }

    public String getQueryText()                         { return queryText; }
    public void setQueryText(String queryText)           { this.queryText = queryText; }

    public Integer getResultCount()                          { return resultCount; }
    public void setResultCount(Integer resultCount)          { this.resultCount = resultCount; }

    public Long getDocumentId()                          { return documentId; }
    public void setDocumentId(Long documentId)           { this.documentId = documentId; }

    public String getIpAddress()                         { return ipAddress; }
    public void setIpAddress(String ipAddress)           { this.ipAddress = ipAddress; }

    public LocalDateTime getSearchedAt()                         { return searchedAt; }
    public void setSearchedAt(LocalDateTime searchedAt)          { this.searchedAt = searchedAt; }
}
