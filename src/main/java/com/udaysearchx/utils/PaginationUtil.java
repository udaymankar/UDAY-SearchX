package com.udaysearchx.utils;

/**
 * PaginationUtil — Computes pagination metadata for search results.
 * Used by SearchController and rendered in results.jsp.
 */
public final class PaginationUtil {

    private PaginationUtil() {}

    /**
     * Builds a PaginationInfo DTO from raw numbers.
     *
     * @param currentPage  1-based current page number
     * @param pageSize     Results per page
     * @param totalCount   Total matching records from COUNT(*) query
     */
    public static PaginationInfo build(int currentPage, int pageSize, int totalCount) {
        int totalPages = (totalCount == 0) ? 1 : (int) Math.ceil((double) totalCount / pageSize);
        currentPage    = Math.max(1, Math.min(currentPage, totalPages));

        int startItem  = totalCount == 0 ? 0 : (currentPage - 1) * pageSize + 1;
        int endItem    = Math.min(currentPage * pageSize, totalCount);

        return new PaginationInfo(currentPage, totalPages, totalCount, pageSize,
                                  startItem, endItem);
    }

    /** Returns SQL OFFSET for a given page and page size. */
    public static int offset(int page, int pageSize) {
        return Math.max(0, (page - 1) * pageSize);
    }

    // ── Inner DTO ──────────────────────────────────────────────────

    public static final class PaginationInfo {

        private final int     currentPage;
        private final int     totalPages;
        private final int     totalCount;
        private final int     pageSize;
        private final int     startItem;
        private final int     endItem;

        private PaginationInfo(int currentPage, int totalPages, int totalCount,
                               int pageSize, int startItem, int endItem) {
            this.currentPage = currentPage;
            this.totalPages  = totalPages;
            this.totalCount  = totalCount;
            this.pageSize    = pageSize;
            this.startItem   = startItem;
            this.endItem     = endItem;
        }

        public int  getCurrentPage()   { return currentPage; }
        public int  getTotalPages()    { return totalPages; }
        public int  getTotalCount()    { return totalCount; }
        public int  getPageSize()      { return pageSize; }
        public int  getStartItem()     { return startItem; }
        public int  getEndItem()       { return endItem; }
        public boolean hasPrevious()   { return currentPage > 1; }
        public boolean hasNext()       { return currentPage < totalPages; }
        public int  getPreviousPage()  { return currentPage - 1; }
        public int  getNextPage()      { return currentPage + 1; }

        /** e.g. "Showing 11–20 of 47 results" */
        public String getSummary() {
            if (totalCount == 0) return "No results found";
            return "Showing " + startItem + "–" + endItem + " of " + totalCount + " result"
                   + (totalCount == 1 ? "" : "s");
        }
    }
}
