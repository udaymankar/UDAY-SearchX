package com.udaysearchx.models;

import java.time.LocalDateTime;

/**
 * SearchHistory — Maps to the `search_history` table.
 * Persists every search query submitted by a logged-in user.
 */
public class SearchHistory {

    private Long          searchId;
    private Long          userId;
    private String        queryText;
    private int           resultCount;
    private String        filtersApplied;   // JSON string from DB
    private String        ipAddress;
    private LocalDateTime searchDate;

    public SearchHistory() {}

    // ── Getters & Setters ──────────────────────────────────────────

    public Long   getSearchId()                          { return searchId; }
    public void   setSearchId(Long v)                    { this.searchId = v; }

    public Long   getUserId()                            { return userId; }
    public void   setUserId(Long v)                      { this.userId = v; }

    public String getQueryText()                         { return queryText; }
    public void   setQueryText(String v)                 { this.queryText = v; }

    public int    getResultCount()                       { return resultCount; }
    public void   setResultCount(int v)                  { this.resultCount = v; }

    public String getFiltersApplied()                    { return filtersApplied; }
    public void   setFiltersApplied(String v)            { this.filtersApplied = v; }

    public String getIpAddress()                         { return ipAddress; }
    public void   setIpAddress(String v)                 { this.ipAddress = v; }

    public LocalDateTime getSearchDate()                 { return searchDate; }
    public void          setSearchDate(LocalDateTime v)  { this.searchDate = v; }
}
