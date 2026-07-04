package com.udaysearchx.index;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * PostingList — The set of documents that contain a specific keyword.
 *
 * Core data structure:
 *   HashMap<Long, PostingEntry>
 *     key  = documentId (Long)
 *     value = PostingEntry (documentId + frequency)
 *
 * A HashMap is used (rather than HashSet<PostingEntry>) to allow O(1)
 * frequency updates without remove-and-re-add when merging.
 *
 * Operations:
 *   add(documentId, frequency)   — upsert: adds new or accumulates frequency
 *   remove(documentId)           — removes one document from this posting list
 *   getDocumentIds()             — returns all document IDs in a HashSet<Long>
 *   getRanked()                  — returns entries sorted by frequency DESC
 *   getEntry(documentId)         — O(1) lookup
 *   contains(documentId)         — O(1) membership test
 *   totalFrequency()             — sum of all frequencies (index-wide signal)
 *   size()                       — number of documents in this list
 *   clear()                      — removes all entries
 *
 * Thread-safety: PostingList is NOT thread-safe on its own.
 * Callers (InvertedIndex) are responsible for synchronisation.
 */
public final class PostingList {

    /** Keyword this list belongs to — stored for diagnostics and serialisation. */
    private final String keyword;

    /** documentId → PostingEntry mapping. Core storage. */
    private final HashMap<Long, PostingEntry> entries;

    public PostingList(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("PostingList keyword must not be blank.");
        }
        this.keyword = keyword.toLowerCase().trim();
        this.entries = new HashMap<>();
    }

    // ── Mutators ──────────────────────────────────────────────────

    /**
     * Adds or updates the posting entry for a document.
     *
     * If documentId already has an entry → frequency is ACCUMULATED (not replaced).
     * This handles re-indexing the same document (e.g., two separate parse passes).
     *
     * @param documentId  DB document ID
     * @param frequency   Number of times this keyword appears in the document
     */
    public void add(long documentId, int frequency) {
        if (documentId <= 0)  throw new IllegalArgumentException("documentId must be positive");
        if (frequency   < 1)  throw new IllegalArgumentException("frequency must be at least 1");

        entries.merge(
            documentId,
            new PostingEntry(documentId, frequency),
            PostingEntry::merge        // accumulate frequency if key already exists
        );
    }

    /**
     * Replaces the frequency for a document (used when re-indexing from scratch).
     * Unlike add(), this overwrites the existing frequency rather than accumulating.
     */
    public void set(long documentId, int frequency) {
        if (documentId <= 0) throw new IllegalArgumentException("documentId must be positive");
        if (frequency  <  1) throw new IllegalArgumentException("frequency must be at least 1");
        entries.put(documentId, new PostingEntry(documentId, frequency));
    }

    /**
     * Removes one document from this posting list.
     * Called when a document is deleted from the system.
     *
     * @return true if the document was present and removed
     */
    public boolean remove(long documentId) {
        return entries.remove(documentId) != null;
    }

    /** Removes all entries from this posting list. */
    public void clear() {
        entries.clear();
    }

    // ── Accessors ─────────────────────────────────────────────────

    /** Returns the keyword this posting list belongs to. */
    public String getKeyword() { return keyword; }

    /**
     * Returns a HashSet of all document IDs in this posting list.
     * Creating a new set preserves the internal map's integrity.
     */
    public HashSet<Long> getDocumentIds() {
        return new HashSet<>(entries.keySet());
    }

    /**
     * Returns all PostingEntry objects sorted by frequency DESCENDING.
     * Highest-frequency documents appear first (for ranking).
     */
    public List<PostingEntry> getRanked() {
        List<PostingEntry> ranked = new ArrayList<>(entries.values());
        Collections.sort(ranked);   // PostingEntry.compareTo() → freq DESC
        return ranked;
    }

    /**
     * O(1) lookup: returns the PostingEntry for a specific document.
     * Returns null if the document is not in this posting list.
     */
    public PostingEntry getEntry(long documentId) {
        return entries.get(documentId);
    }

    /**
     * O(1) membership check.
     * Returns true if the document has this keyword in its content.
     */
    public boolean contains(long documentId) {
        return entries.containsKey(documentId);
    }

    /** Number of documents in this posting list. */
    public int size() { return entries.size(); }

    /** Returns true if no documents are listed for this keyword. */
    public boolean isEmpty() { return entries.isEmpty(); }

    /**
     * Total keyword occurrences across all documents in this list.
     * Used as a global importance signal: high total = common keyword.
     */
    public int totalFrequency() {
        return entries.values().stream()
                      .mapToInt(PostingEntry::getFrequency)
                      .sum();
    }

    /**
     * Returns the maximum frequency of this keyword in any single document.
     * Used for normalising TF scores.
     */
    public int maxFrequency() {
        return entries.values().stream()
                      .mapToInt(PostingEntry::getFrequency)
                      .max()
                      .orElse(0);
    }

    // ── Diagnostics ───────────────────────────────────────────────

    /**
     * Returns a snapshot of the raw backing map for diagnostics or serialisation.
     * The returned map is unmodifiable.
     */
    public Map<Long, PostingEntry> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(entries));
    }

    @Override
    public String toString() {
        return "PostingList{keyword='" + keyword + "', docs=" + entries.size()
               + ", totalFreq=" + totalFrequency() + "}";
    }
}
