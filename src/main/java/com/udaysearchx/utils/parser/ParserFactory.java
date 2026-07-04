package com.udaysearchx.utils.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * ParserFactory — Returns the correct DocumentParser for a given file.
 *
 * Dispatch is based on file extension (lowercase, with dot):
 *   .pdf  → PdfParser
 *   .docx → DocxParser
 *   .txt  → TxtParser
 *
 * All parsers are singletons (one instance per factory, reused across calls)
 * because each implementation is stateless.
 *
 * Usage:
 * <pre>
 *   DocumentParser parser = ParserFactory.forFile("report.pdf");
 *   String text = parser.extract(file);
 * </pre>
 *
 * Or via the convenience method:
 * <pre>
 *   String text = ParserFactory.extractText(file);
 * </pre>
 */
public final class ParserFactory {

    private static final Logger log = LoggerFactory.getLogger(ParserFactory.class);

    /**
     * Singleton parser instances — stateless, reuse is safe.
     * Stored in an immutable map keyed by supported extension.
     */
    private static final Map<String, DocumentParser> PARSERS = Map.of(
        ".pdf",  new PdfParser(),
        ".docx", new DocxParser(),
        ".txt",  new TxtParser()
    );

    private ParserFactory() {}

    // ── Public API ────────────────────────────────────────────────

    /**
     * Returns the DocumentParser that handles the given filename's extension.
     *
     * @param filename   Original or stored filename (path or bare name)
     * @return           DocumentParser for the format
     * @throws UnsupportedOperationException if the extension has no registered parser
     */
    public static DocumentParser forFile(String filename) {
        String ext = extractExtension(filename);
        DocumentParser parser = PARSERS.get(ext);

        if (parser == null) {
            throw new UnsupportedOperationException(
                "No parser registered for extension '" + ext + "'. "
                + "Supported: " + PARSERS.keySet()
            );
        }

        log.debug("ParserFactory: dispatching '{}' → {}", filename, parser.getClass().getSimpleName());
        return parser;
    }

    /**
     * Convenience method: obtains the correct parser and calls extract() in one step.
     *
     * @param file  The file to parse (must exist)
     * @return      Cleaned extracted text
     * @throws Exception if the parser encounters an error
     */
    public static String extractText(java.io.File file) throws Exception {
        DocumentParser parser = forFile(file.getName());
        return parser.extract(file);
    }

    /**
     * Returns true if the given filename's extension has a registered parser.
     * Used for pre-validation before calling forFile().
     */
    public static boolean supports(String filename) {
        return PARSERS.containsKey(extractExtension(filename));
    }

    /**
     * Returns the set of all supported extensions.
     * Example: [".pdf", ".docx", ".txt"]
     */
    public static java.util.Set<String> supportedExtensions() {
        return PARSERS.keySet();
    }

    // ── Private ───────────────────────────────────────────────────

    /**
     * Extracts lowercase file extension including the dot.
     * Returns ".bin" for files without an extension.
     */
    private static String extractExtension(String filename) {
        if (filename == null || filename.isBlank()) return ".bin";
        // Handle full paths — take only the base name portion
        String name = filename.contains("/")  ? filename.substring(filename.lastIndexOf('/') + 1)  : filename;
        name         = name.contains("\\")    ? name.substring(name.lastIndexOf('\\') + 1)          : name;
        int dot = name.lastIndexOf('.');
        return (dot >= 0) ? name.substring(dot).toLowerCase() : ".bin";
    }
}
