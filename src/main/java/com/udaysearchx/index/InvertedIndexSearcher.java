package com.udaysearchx.index;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * InvertedIndexSearcher — Queries the InvertedIndex for ranked document results.
 *
 * Supports three search modes:
 *
 *   searchAny(keywords)  — OR mode: returns documents containing ANY keyword
 *   searchAll(keywords)  — AND mode: returns documents containing ALL keywords
 *   searchRanked(keywords, mode) — unified entry point with TF-based ranking
 *
 * Ranking algorithm (Term Frequency scoring):
 *   For each candidate document, compute a composite score:
 *
 *     score(doc, keywords) = Σ  frequency(keyword, doc)
 *                                    ────────────────────
 *                              totalFrequency(keyword) + 1
 *
 *   The denominator (totalFrequency + 1) normalises for common keywords
 *   (keywords that appear in many documents carry less per-document weight).
 *   This is a simplified TF-IDF: TF / (DF + 1).
 *
 * Result:
 *   Returns a List<SearchHit> (documentId + score) sorted by score DESC.
 *   Callers use the documentId list to fetch full Document objects from DB.
 *
 * Thread-safety:
 *   InvertedIndexSearcher holds only a reference to the shared InvertedIndex.
 *   All reads delegate to InvertedIndex's synchronized methods.
 *   This class itself is stateless and thread-safe.
 */
public final class InvertedIndexSearcher {

    private static final Logger log = LoggerFactory.getLogger(InvertedIndexSearcher.class);

    /** The shared in-memory inverted index to query. */
    private final InvertedIndex invertedIndex;

    public InvertedIndexSearcher(InvertedIndex invertedIndex) {
        if (invertedIndex == null) throw new IllegalArgumentException("InvertedIndex must not be null");
        this.invertedIndex = invertedIndex;
    }

    // ── Public search API ─────────────────────────────────────────

    /**
     * OR search — returns all documents that contain at least ONE of the keywords.
     * Ranked by composite TF score (most relevant documents first).
     *
     * Example: keywords = ["invoice", "tax"]
     *   Returns docs with "invoice" OR "tax", ranked by how frequently
     *   and exclusively they contain those words.
     *
     * @param keywords  List of normalised, stop-word-filtered keywords
     * @return          Ranked list of SearchHit (documentId + score)
     */
    public List<SearchHit> searchAny(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) return Collections.emptyList();

        // Union of all document IDs across all keywords
        HashSet<Long> candidates = new HashSet<>();
        for (String keyword : keywords) {
            candidates.addAll(invertedIndex.getDocumentIds(keyword));
        }

        log.debug("InvertedIndexSearcher.searchAny: {} keywords → {} candidate docs",
                  keywords.size(), candidates.size());

        return rankCandidates(candidates, keywords);
    }

    /**
     * AND search — returns only documents that contain ALL of the keywords.
     * Ranked by composite TF score.
     *
     * Example: keywords = ["invoice", "tax"]
     *   Returns only docs that have BOTH "invoice" AND "tax".
     *
     * @param keywords  List of normalised, stop-word-filtered keywords
     * @return          Ranked list of SearchHit (documentId + score)
     */
    public List<SearchHit> searchAll(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) return Collections.emptyList();

        // Intersection: start with docs for first keyword, then intersect with each subsequent
        HashSet<Long> candidates = null;

        for (String keyword : keywords) {
            HashSet<Long> docIds = invertedIndex.getDocumentIds(keyword);

            if (candidates == null) {
                candidates = docIds;                      // first keyword seeds the set
            } else {
                candidates.retainAll(docIds);             // HashSet.retainAll = intersection
            }

            if (candidates.isEmpty()) {
                log.debug("InvertedIndexSearcher.searchAll: no matches after keyword='{}'", keyword);
                return Collections.emptyList();           // short-circuit — intersection is empty
            }
        }

        log.debug("InvertedIndexSearcher.searchAll: {} keywords → {} candidate docs",
                  keywords.size(), candidates == null ? 0 : candidates.size());

        return rankCandidates(candidates == null ? new HashSet<>() : candidates, keywords);
    }

    /**
     * Unified ranked search entry point.
     *
     * @param keywords  Normalised keyword list
     * @param mode      SearchMode.OR (broad) or SearchMode.AND (strict)
     * @return          Ranked list of SearchHit
     */
    public List<SearchHit> searchRanked(List<String> keywords, SearchMode mode) {
        return switch (mode) {
            case OR  -> searchAny(keywords);
            case AND -> searchAll(keywords);
        };
    }

    /**
     * Single-keyword search convenience method.
     * Delegates to searchAny with a single-element list.
     */
    public List<SearchHit> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return Collections.emptyList();
        return searchAny(List.of(keyword.toLowerCase().trim()));
    }

    // ── Ranking ───────────────────────────────────────────────────

    /**
     * Computes a TF-IDF-inspired score for each candidate document and sorts DESC.
     *
     * Score formula (per document, per keyword):
     *   termScore = frequency(kw, doc) / (totalFrequency(kw) + 1)
     *
     * Final score for a document = sum of termScores across all query keywords.
     * This naturally boosts documents that match many query keywords with high frequency.
     *
     * @param candidates  Set of candidate document IDs (from union or intersection)
     * @param keywords    Query keywords (for score computation)
     * @return            Scored, ranked list of SearchHit
     */
    private List<SearchHit> rankCandidates(Set<Long> candidates, List<String> keywords) {
        if (candidates.isEmpty()) return Collections.emptyList();

        // documentId → accumulated score
        HashMap<Long, Double> scores = new HashMap<>();

        for (String keyword : keywords) {
            Optional<PostingList> listOpt = invertedIndex.getPostingList(keyword);
            if (listOpt.isEmpty()) continue;

            PostingList postingList  = listOpt.get();
            int         totalFreq    = postingList.totalFrequency();
            double      denominator  = totalFreq + 1.0;

            for (Long docId : candidates) {
                PostingEntry entry = postingList.getEntry(docId);
                if (entry == null) continue;

                double termScore = entry.getFrequency() / denominator;
                scores.merge(docId, termScore, Double::sum);
            }
        }

        // Build SearchHit list and sort by score DESC
        List<SearchHit> hits = new ArrayList<>(scores.size());
        for (Map.Entry<Long, Double> e : scores.entrySet()) {
            hits.add(new SearchHit(e.getKey(), e.getValue()));
        }
        Collections.sort(hits);   // SearchHit.compareTo → score DESC

        log.debug("InvertedIndexSearcher.rankCandidates: {} candidates → {} scored hits",
                  candidates.size(), hits.size());

        return hits;
    }

    // ── Inner types ───────────────────────────────────────────────

    /** Search mode for unified searchRanked() entry point. */
    public enum SearchMode {
        /** OR mode — documents matching ANY keyword. */
        OR,
        /** AND mode — documents matching ALL keywords. */
        AND
    }

    /**
     * SearchHit — A ranked search result from the in-memory index.
     *
     * documentId — DB primary key of the matching document
     * score      — Composite TF-IDF-inspired relevance score (higher = more relevant)
     *
     * Callers use the documentId to fetch the full Document from the database.
     * This keeps the in-memory index decoupled from DB schema.
     */
    public static final class SearchHit implements Comparable<SearchHit> {

        private final long   documentId;
        private final double score;

        public SearchHit(long documentId, double score) {
            this.documentId = documentId;
            this.score      = score;
        }

        public long   getDocumentId() { return documentId; }
        public double getScore()      { return score; }

        /** Returns score as 0–100 integer for UI progress bars. */
        public int getScorePercent() {
            return (int) Math.min(100, Math.round(score * 100));
        }

        /** Natural order: DESCENDING by score (highest relevance first). */
        @Override
        public int compareTo(SearchHit other) {
            // Higher score → lower sort index
            int cmp = Double.compare(other.score, this.score);
            return (cmp != 0) ? cmp : Long.compare(this.documentId, other.documentId);
        }

        @Override
        public String toString() {
            return "SearchHit{docId=" + documentId
                   + ", score=" + String.format("%.4f", score) + "}";
        }
    }
}
