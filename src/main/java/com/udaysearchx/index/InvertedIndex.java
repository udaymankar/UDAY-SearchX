package com.udaysearchx.index;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * InvertedIndex — In-memory inverted index mapping keywords to document postings.
 *
 * Core data structure:
 *
 *   HashMap<String, PostingList>
 *     key   = keyword (lowercase, normalised)
 *     value = PostingList → HashMap<Long, PostingEntry>
 *                               └─ documentId → (documentId, frequency)
 *
 * Visualised:
 *
 *   "invoice" → PostingList [ doc#3(freq=7), doc#9(freq=2), doc#14(freq=1) ]
 *   "tax"     → PostingList [ doc#3(freq=4), doc#7(freq=3) ]
 *   "report"  → PostingList [ doc#1(freq=12), doc#3(freq=5), doc#7(freq=1) ]
 *
 * Thread-safety:
 *   All public mutators are synchronized on this instance.
 *   Read operations (get, contains, stats) are also synchronized for consistency.
 *   This makes InvertedIndex safe to use from IndexingService's thread pool.
 *
 * Lifecycle:
 *   One singleton InvertedIndex is managed by InvertedIndexBuilder and shared
 *   across IndexingService and InvertedIndexSearcher.
 *   The index is rebuilt from the DB on application startup via InvertedIndexBuilder.
 */
public final class InvertedIndex {

    private static final Logger log = LoggerFactory.getLogger(InvertedIndex.class);

    /**
     * Primary index structure.
     * keyword (String) → PostingList (backed by HashMap<Long, PostingEntry>)
     */
    private final HashMap<String, PostingList> index;

    /**
     * Reverse map: documentId → Set of keywords indexed for that document.
     * Used by removeDocument() to efficiently clean up all postings for a deleted doc.
     *
     * HashSet<String> per document — O(1) keyword lookup per doc.
     */
    private final HashMap<Long, HashSet<String>> documentKeywords;

    public InvertedIndex() {
        this.index            = new HashMap<>();
        this.documentKeywords = new HashMap<>();
    }

    // ── Write operations ──────────────────────────────────────────

    /**
     * Adds or updates a keyword → document posting in the index.
     *
     * If the keyword has no existing PostingList, one is created.
     * If the document already has an entry for this keyword, frequency is accumulated.
     *
     * Also updates the reverse map (documentKeywords) for fast removeDocument().
     *
     * @param keyword    Normalised keyword (stop words already removed)
     * @param documentId DB primary key of the document
     * @param frequency  Number of times this keyword appears in the document
     */
    public synchronized void addPosting(String keyword, long documentId, int frequency) {
        if (keyword == null || keyword.isBlank()) return;

        String normalised = keyword.toLowerCase().trim();

        // Forward index: keyword → PostingList
        index.computeIfAbsent(normalised, PostingList::new)
             .add(documentId, frequency);

        // Reverse index: documentId → Set<keyword>
        documentKeywords.computeIfAbsent(documentId, k -> new HashSet<>())
                        .add(normalised);
    }

    /**
     * Adds all keyword frequencies from a token-frequency map for one document.
     * Convenience method used by InvertedIndexBuilder.
     *
     * @param documentId      DB document ID
     * @param tokenFrequency  Map of keyword → frequency for this document
     */
    public synchronized void addDocument(long documentId,
                                          Map<String, Integer> tokenFrequency) {
        for (Map.Entry<String, Integer> entry : tokenFrequency.entrySet()) {
            addPosting(entry.getKey(), documentId, entry.getValue());
        }
        log.debug("InvertedIndex: added documentId={} with {} keywords",
                  documentId, tokenFrequency.size());
    }

    /**
     * Removes all index entries for a document (called on document deletion).
     *
     * Uses the reverse map to find and clean up every keyword posting
     * that references this document — O(K) where K = keyword count for the doc.
     *
     * @param documentId DB primary key of the document to remove
     */
    public synchronized void removeDocument(long documentId) {
        HashSet<String> keywords = documentKeywords.remove(documentId);
        if (keywords == null || keywords.isEmpty()) {
            log.warn("InvertedIndex: removeDocument({}) — no keywords found", documentId);
            return;
        }

        int removedPostings = 0;
        for (String keyword : keywords) {
            PostingList list = index.get(keyword);
            if (list != null) {
                list.remove(documentId);
                removedPostings++;
                // Clean up the keyword entry if its posting list is now empty
                if (list.isEmpty()) {
                    index.remove(keyword);
                }
            }
        }

        log.info("InvertedIndex: removed documentId={}, cleared {} postings",
                 documentId, removedPostings);
    }

    /**
     * Clears the entire index.
     * Used when rebuilding the index from the database on startup.
     */
    public synchronized void clear() {
        index.clear();
        documentKeywords.clear();
        log.info("InvertedIndex: cleared all entries");
    }

    // ── Read operations ───────────────────────────────────────────

    /**
     * Returns the PostingList for a keyword, or empty Optional if not found.
     * The returned PostingList is live (not a copy) — callers must not modify it.
     */
    public synchronized Optional<PostingList> getPostingList(String keyword) {
        if (keyword == null || keyword.isBlank()) return Optional.empty();
        return Optional.ofNullable(index.get(keyword.toLowerCase().trim()));
    }

    /**
     * Returns all document IDs that contain the given keyword.
     * Returns an empty HashSet if the keyword is not in the index.
     */
    public synchronized HashSet<Long> getDocumentIds(String keyword) {
        if (keyword == null || keyword.isBlank()) return new HashSet<>();
        PostingList list = index.get(keyword.toLowerCase().trim());
        return (list != null) ? list.getDocumentIds() : new HashSet<>();
    }

    /**
     * Returns all keywords indexed for a specific document.
     * Returns an empty HashSet if the document has no index entries.
     */
    public synchronized HashSet<String> getKeywordsForDocument(long documentId) {
        HashSet<String> kws = documentKeywords.get(documentId);
        return (kws != null) ? new HashSet<>(kws) : new HashSet<>();
    }

    /**
     * O(1) check: is this keyword present in the index?
     */
    public synchronized boolean containsKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return false;
        return index.containsKey(keyword.toLowerCase().trim());
    }

    /**
     * O(1) check: has this document been indexed?
     */
    public synchronized boolean containsDocument(long documentId) {
        return documentKeywords.containsKey(documentId);
    }

    // ── Statistics ────────────────────────────────────────────────

    /** Total number of unique keywords in the index. */
    public synchronized int keywordCount()  { return index.size(); }

    /** Total number of documents in the reverse index. */
    public synchronized int documentCount() { return documentKeywords.size(); }

    /**
     * Total number of (keyword, document) posting pairs across the whole index.
     * Useful for memory/size diagnostics.
     */
    public synchronized long totalPostings() {
        return index.values().stream().mapToLong(PostingList::size).sum();
    }

    /**
     * Returns an unmodifiable snapshot of the raw index map.
     * Useful for serialisation, admin views, or test assertions.
     */
    public synchronized Map<String, PostingList> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(index));
    }

    // ── Diagnostics ───────────────────────────────────────────────

    @Override
    public synchronized String toString() {
        return "InvertedIndex{keywords=" + index.size()
               + ", documents=" + documentKeywords.size()
               + ", totalPostings=" + totalPostings() + "}";
    }
}
