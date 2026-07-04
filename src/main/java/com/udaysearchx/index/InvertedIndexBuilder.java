package com.udaysearchx.index;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * InvertedIndexBuilder — Populates InvertedIndex from extracted document text.
 *
 * Responsibilities:
 *   1. Tokenise raw extracted text into individual keywords
 *   2. Filter stop words
 *   3. Count term frequency (TF) per token per document
 *   4. Write token → (documentId, frequency) into the shared InvertedIndex
 *
 * This class is stateless — it holds a reference to the shared InvertedIndex
 * but manages no state of its own. It is safe to use from multiple threads
 * because InvertedIndex.addDocument() is synchronized.
 *
 * Tokenisation rules:
 *   - Lowercase all tokens
 *   - Remove non-alphanumeric characters (punctuation, symbols)
 *   - Skip tokens shorter than MIN_TOKEN_LENGTH characters
 *   - Skip stop words (common English words that add no search value)
 *   - Cap at MAX_UNIQUE_TOKENS unique keywords per document to bound memory
 */
public final class InvertedIndexBuilder {

    private static final Logger log = LoggerFactory.getLogger(InvertedIndexBuilder.class);

    /** Minimum token length to index (skips 1-2 char tokens like "a", "is"). */
    private static final int MIN_TOKEN_LENGTH = 3;

    /** Maximum unique keywords indexed per document (prevents runaway memory). */
    private static final int MAX_UNIQUE_TOKENS = 2_000;

    /**
     * Common English stop words excluded from the index.
     * Synchronised with IndexingService.STOP_WORDS.
     */
    private static final Set<String> STOP_WORDS = Set.of(
        "the","and","for","are","but","not","you","all","can","had","her",
        "was","one","our","out","day","get","has","him","his","how","man",
        "new","now","old","see","two","way","who","boy","did","its","let",
        "put","say","she","too","use","this","that","with","from","they",
        "have","will","been","were","said","each","what","when","then","time",
        "into","than","more","also","would","there","their","about","which",
        "these","other","after","first","your","some","could","them","being",
        "just","over","such","very","even","most","only","take","made","well"
    );

    /** The shared in-memory inverted index this builder populates. */
    private final InvertedIndex invertedIndex;

    public InvertedIndexBuilder(InvertedIndex invertedIndex) {
        if (invertedIndex == null) throw new IllegalArgumentException("InvertedIndex must not be null");
        this.invertedIndex = invertedIndex;
    }

    // ── Public API ────────────────────────────────────────────────

    /**
     * Indexes a document by:
     *   1. Tokenising the extracted text
     *   2. Computing term frequency (TF) for each token
     *   3. Adding all (token, documentId, frequency) triples to the InvertedIndex
     *
     * Idempotent: calling this twice for the same documentId will accumulate
     * frequency counts. Call InvertedIndex.removeDocument() first to re-index.
     *
     * @param documentId    DB primary key of the document
     * @param extractedText Plain text as returned by FileParserService
     */
    public void buildFromText(long documentId, String extractedText) {
        if (documentId <= 0) {
            throw new IllegalArgumentException("documentId must be positive");
        }
        if (extractedText == null || extractedText.isBlank()) {
            log.warn("InvertedIndexBuilder: empty text for documentId={} — skipping", documentId);
            return;
        }

        Map<String, Integer> termFrequency = computeTermFrequency(extractedText);

        if (termFrequency.isEmpty()) {
            log.warn("InvertedIndexBuilder: no indexable tokens in documentId={}", documentId);
            return;
        }

        invertedIndex.addDocument(documentId, termFrequency);

        log.info("InvertedIndexBuilder: indexed documentId={} with {} unique tokens",
                 documentId, termFrequency.size());
    }

    /**
     * Removes all index entries for a document.
     * Delegates directly to InvertedIndex.removeDocument().
     *
     * @param documentId DB primary key of the document to de-index
     */
    public void removeDocument(long documentId) {
        invertedIndex.removeDocument(documentId);
        log.info("InvertedIndexBuilder: removed documentId={} from index", documentId);
    }

    /**
     * Re-indexes a document by removing the old entries first, then rebuilding.
     * Safe to call when a document's content has changed.
     */
    public void reIndex(long documentId, String newExtractedText) {
        invertedIndex.removeDocument(documentId);
        buildFromText(documentId, newExtractedText);
        log.info("InvertedIndexBuilder: re-indexed documentId={}", documentId);
    }

    // ── Tokenisation ──────────────────────────────────────────────

    /**
     * Converts raw text into a term-frequency map.
     *
     * Algorithm:
     *   1. Lowercase the text
     *   2. Replace non-alphanumeric chars with spaces
     *   3. Split on whitespace
     *   4. Skip tokens shorter than MIN_TOKEN_LENGTH
     *   5. Skip stop words
     *   6. Count occurrences → HashMap<token, frequency>
     *   7. Cap at MAX_UNIQUE_TOKENS unique tokens
     *
     * @param text Raw extracted document text
     * @return     Map of token → occurrence count, capped at MAX_UNIQUE_TOKENS entries
     */
    public Map<String, Integer> computeTermFrequency(String text) {
        if (text == null || text.isBlank()) return new HashMap<>();

        String[] tokens = text.toLowerCase()
                              .replaceAll("[^a-z0-9\\s]", " ")
                              .trim()
                              .split("\\s+");

        HashMap<String, Integer> termFrequency = new HashMap<>();

        for (String token : tokens) {
            if (token.length() < MIN_TOKEN_LENGTH) continue;
            if (STOP_WORDS.contains(token))        continue;

            // Merge: increment frequency if token already seen
            termFrequency.merge(token, 1, Integer::sum);

            // Cap unique tokens per document
            if (termFrequency.size() >= MAX_UNIQUE_TOKENS) {
                log.debug("InvertedIndexBuilder: token cap ({}) reached for document",
                          MAX_UNIQUE_TOKENS);
                break;
            }
        }

        return termFrequency;
    }

    /**
     * Returns the set of stop words used during tokenisation.
     * Exposed for testing and diagnostics.
     */
    public Set<String> getStopWords() {
        return STOP_WORDS;
    }
}
