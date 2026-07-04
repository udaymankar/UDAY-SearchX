package com.udaysearchx.models;

/**
 * SearchQuery — Encapsulates user-submitted search parameters.
 *
 * Phase 4 — Search Engine
 */
public class SearchQuery {

    private String keyword;
    private String fileType;        // optional filter: pdf, docx, txt …
    private String dateFrom;        // optional filter: yyyy-MM-dd
    private String dateTo;          // optional filter: yyyy-MM-dd
    private String searchMode;      // SIMPLE | ADVANCED
    private int    page;
    private int    pageSize;

    public SearchQuery() {
        this.page     = 1;
        this.pageSize = 10;
        this.searchMode = "SIMPLE";
    }

    // ── Getters & Setters ─────────────────────────────────────
    public String getKeyword()                   { return keyword; }
    public void setKeyword(String keyword)       { this.keyword = keyword; }

    public String getFileType()                  { return fileType; }
    public void setFileType(String fileType)     { this.fileType = fileType; }

    public String getDateFrom()                  { return dateFrom; }
    public void setDateFrom(String dateFrom)     { this.dateFrom = dateFrom; }

    public String getDateTo()                    { return dateTo; }
    public void setDateTo(String dateTo)         { this.dateTo = dateTo; }

    public String getSearchMode()                        { return searchMode; }
    public void setSearchMode(String searchMode)         { this.searchMode = searchMode; }

    public int getPage()                         { return page; }
    public void setPage(int page)                { this.page = Math.max(1, page); }

    public int getPageSize()                         { return pageSize; }
    public void setPageSize(int pageSize)            { this.pageSize = pageSize; }

    /** Returns OFFSET value for SQL LIMIT/OFFSET pagination. */
    public int getOffset() { return (page - 1) * pageSize; }
}
