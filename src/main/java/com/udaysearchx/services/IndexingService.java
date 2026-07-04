package com.udaysearchx.services;

import com.udaysearchx.dao.DocumentDAO;
import com.udaysearchx.dao.SearchIndexDAO;
import com.udaysearchx.dao.impl.DocumentDAOImpl;
import com.udaysearchx.dao.impl.SearchIndexDAOImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * IndexingService — Parses uploaded documents and populates the keyword index.
 *
 * Flow (triggered after document upload):
 *   1. Parse text from file via FileParserService (PDFBox / POI / NIO)
 *   2. Tokenise text into keywords
 *   3. Store keywords + document_keywords via SearchIndexDAO.upsertIndex()
 *   4. Update document status → INDEXED or FAILED
 *
 * Runs on a fixed 4-thread pool so uploads never block the HTTP thread.
 */
public class IndexingService {

    private static final Logger log = LoggerFactory.getLogger(IndexingService.class);

    private final ExecutorService   threadPool;
    private final FileParserService parserService;
    private final SearchIndexDAO    searchIndexDAO;
    private final DocumentDAO       documentDAO;

    public IndexingService() {
        this.threadPool     = Executors.newFixedThreadPool(4,
            r -> { Thread t = new Thread(r, "indexing-pool"); t.setDaemon(true); return t; });
        this.parserService  = new FileParserService();
        this.searchIndexDAO = new SearchIndexDAOImpl();
        this.documentDAO    = new DocumentDAOImpl();
    }

    // ── Schedule indexing ─────────────────────────────────────────

    /**
     * Non-blocking: submits indexing task to the background pool.
     * Document status is updated to INDEXED or FAILED inside the task.
     *
     * @param documentId DB ID of the uploaded document
     * @param filePath   Absolute path of the stored file
     */
    public void scheduleIndexing(long documentId, String filePath) {
        log.info("Scheduling indexing for documentId={} path={}", documentId, filePath);

        threadPool.submit(() -> {
            try {
                // 1. Extract plain text from file
                String text = parserService.extractText(filePath);

                // 2. Build keyword string from extracted text
                String keywords = tokenise(text);

                // 3. Write keyword index to DB
                searchIndexDAO.upsertIndex(documentId, keywords);

                // 4. Mark document as INDEXED
                documentDAO.updateStatus(documentId, "INDEXED");

                log.info("Indexing complete for documentId={}", documentId);

            } catch (Exception e) {
                // 5. Mark as FAILED — never propagate; log for ops visibility
                log.error("Indexing failed for documentId={}: {}", documentId, e.getMessage(), e);
                try {
                    documentDAO.updateStatus(documentId, "FAILED");
                } catch (Exception dbEx) {
                    log.error("Also failed to set FAILED status for documentId={}", documentId, dbEx);
                }
            }
        });
    }

    // ── Remove index ──────────────────────────────────────────────

    /**
     * Removes all keyword index entries for a deleted document.
     * Called synchronously from DocumentService.deleteDocument().
     */
    public void removeIndex(long documentId) {
        try {
            searchIndexDAO.deleteIndex(documentId);
            log.info("Removed index for documentId={}", documentId);
        } catch (Exception e) {
            log.error("Failed to remove index for documentId={}", documentId, e);
        }
    }

    // ── Lifecycle ─────────────────────────────────────────────────

    /**
     * Graceful shutdown — waits up to 30 s for in-progress tasks.
     * Called from AppContextListener.contextDestroyed().
     */
    public void shutdown() {
        if (!threadPool.isShutdown()) {
            log.info("Shutting down IndexingService thread pool...");
            threadPool.shutdown();
            try {
                if (!threadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                    threadPool.shutdownNow();
                    log.warn("IndexingService pool forced shutdown after 30s");
                }
            } catch (InterruptedException e) {
                threadPool.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    // ── Tokeniser ─────────────────────────────────────────────────

    /**
     * Converts extracted text into a space-separated keyword string.
     *
     * Rules:
     *  - Lowercase all tokens
     *  - Remove punctuation
     *  - Remove stop words (common English words)
     *  - Remove tokens shorter than 3 characters
     *  - Deduplicate tokens (LinkedHashSet via stream)
     *  - Limit to 2000 tokens to prevent oversized inserts
     */
    private String tokenise(String text) {
        if (text == null || text.isBlank()) return "";

        java.util.LinkedHashSet<String> unique = new java.util.LinkedHashSet<>();
        String[] tokens = text.toLowerCase()
                              .replaceAll("[^a-z0-9\\s]", " ")
                              .trim()
                              .split("\\s+");

        for (String token : tokens) {
            if (token.length() >= 3 && !STOP_WORDS.contains(token)) {
                unique.add(token);
                if (unique.size() >= 2000) break;
            }
        }

        return String.join(" ", unique);
    }

    /** Common English stop words to skip during indexing. */
    private static final java.util.Set<String> STOP_WORDS = java.util.Set.of(
        "the","and","for","are","but","not","you","all","can","had","her",
        "was","one","our","out","day","get","has","him","his","how","man",
        "new","now","old","see","two","way","who","boy","did","its","let",
        "put","say","she","too","use","this","that","with","from","they",
        "have","will","been","were","said","each","what","when","then","time",
        "into","than","more","also","would","there","their","about","which",
        "these","other","after","first","your","some","could","them","being"
    );
}
