package com.udaysearchx.models;

/**
 * DashboardStats — Aggregate statistics DTO for the user dashboard.
 * Populated by DashboardDAO in a single DB round-trip.
 */
public class DashboardStats {

    private int  totalDocuments;
    private int  indexedDocuments;
    private int  totalSearches;
    private int  totalBookmarks;
    private long totalStorageBytes;

    public DashboardStats() {}

    // ── Getters & Setters ──────────────────────────────────────────

    public int  getTotalDocuments()               { return totalDocuments; }
    public void setTotalDocuments(int v)          { this.totalDocuments = v; }

    public int  getIndexedDocuments()             { return indexedDocuments; }
    public void setIndexedDocuments(int v)        { this.indexedDocuments = v; }

    public int  getTotalSearches()                { return totalSearches; }
    public void setTotalSearches(int v)           { this.totalSearches = v; }

    public int  getTotalBookmarks()               { return totalBookmarks; }
    public void setTotalBookmarks(int v)          { this.totalBookmarks = v; }

    public long getTotalStorageBytes()            { return totalStorageBytes; }
    public void setTotalStorageBytes(long v)      { this.totalStorageBytes = v; }

    /** Returns storage in MB (rounded to 2 decimal places). */
    public double getStorageMb() {
        return Math.round((totalStorageBytes / (1024.0 * 1024.0)) * 100.0) / 100.0;
    }
}
