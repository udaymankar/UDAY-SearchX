package com.udaysearchx.index;

import java.util.Objects;

/**
 * PostingEntry — Represents one document's entry in a keyword's posting list.
 *
 * Stores:
 *   documentId — the DB primary key of the matched document
 *   frequency  — how many times the keyword appears in that document
 *
 * Identity: equality and hashCode are based on documentId ONLY.
 * This allows PostingEntry objects to be stored in a HashSet where each
 * documentId appears at most once per keyword, regardless of frequency.
 *
 * Immutability: PostingEntry is effectively immutable after construction.
 * To update frequency (e.g., on re-index), create a new instance via merge().
 *
 * Used by:
 *   PostingList — holds a HashSet<PostingEntry> per keyword
 *   InvertedIndexSearcher — sorts entries by frequency for ranking
 */
public final class PostingEntry implements Comparable<PostingEntry> {

    private final long documentId;
    private final int  frequency;

    public PostingEntry(long documentId, int frequency) {
        if (documentId <= 0) throw new IllegalArgumentException("documentId must be positive");
        if (frequency  <  1) throw new IllegalArgumentException("frequency must be at least 1");
        this.documentId = documentId;
        this.frequency  = frequency;
    }

    // ── Accessors ─────────────────────────────────────────────────

    public long getDocumentId() { return documentId; }
    public int  getFrequency()  { return frequency; }

    // ── Merge ─────────────────────────────────────────────────────

    /**
     * Returns a NEW PostingEntry with frequency added to this entry's frequency.
     * Used when a keyword is re-indexed for the same document (e.g., document update).
     */
    public PostingEntry merge(PostingEntry other) {
        if (this.documentId != other.documentId) {
            throw new IllegalArgumentException("Cannot merge entries for different documents.");
        }
        return new PostingEntry(this.documentId, this.frequency + other.frequency);
    }

    /**
     * Returns a NEW PostingEntry with frequency set to the given value.
     * Used to replace an existing entry in the posting list with a fresh count.
     */
    public PostingEntry withFrequency(int newFrequency) {
        return new PostingEntry(this.documentId, newFrequency);
    }

    // ── Comparable ────────────────────────────────────────────────

    /**
     * Natural order: DESCENDING by frequency.
     * Allows sorted collections (e.g., TreeSet, Collections.sort)
     * to rank higher-frequency documents first.
     */
    @Override
    public int compareTo(PostingEntry other) {
        // Higher frequency → lower sort index (descending)
        int cmp = Integer.compare(other.frequency, this.frequency);
        // Break ties by documentId (ascending) for determinism
        return (cmp != 0) ? cmp : Long.compare(this.documentId, other.documentId);
    }

    // ── Equality — based on documentId ONLY ───────────────────────

    /**
     * Two PostingEntry objects are equal if they refer to the same document,
     * regardless of frequency. This makes HashSet<PostingEntry> act as a
     * document-deduplicated posting list.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PostingEntry)) return false;
        return this.documentId == ((PostingEntry) obj).documentId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(documentId);
    }

    @Override
    public String toString() {
        return "PostingEntry{docId=" + documentId + ", freq=" + frequency + "}";
    }
}
