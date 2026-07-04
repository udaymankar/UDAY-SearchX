package com.udaysearchx.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * FileUtil — Static helpers for file upload validation, storage, and deletion.
 *
 * Upload directory is read from application.properties:
 *   upload.dir = /path/to/uploads/documents
 *
 * File naming: UUID + original extension → prevents path-traversal attacks.
 */
public final class FileUtil {

    private static final Logger log = LoggerFactory.getLogger(FileUtil.class);

    /** Allowed MIME types for upload. */
    public static final Set<String> ALLOWED_MIME_TYPES = Set.of(
        "application/pdf",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document", // .docx
        "text/plain"
    );

    /** Allowed file extensions (lowercase, with dot). */
    public static final Set<String> ALLOWED_EXTENSIONS = Set.of(
        ".pdf", ".docx", ".txt"
    );

    /** Maximum allowed upload size: 50 MB */
    public static final long MAX_FILE_SIZE_BYTES = 52_428_800L;

    private FileUtil() {}

    // ── Validation ────────────────────────────────────────────────

    /**
     * Validates MIME type against the allowed set.
     * @throws IllegalArgumentException if type is not allowed
     */
    public static void validateMimeType(String mimeType) {
        if (mimeType == null || !ALLOWED_MIME_TYPES.contains(mimeType.toLowerCase().trim())) {
            throw new IllegalArgumentException(
                "File type not supported. Allowed types: PDF, DOCX, TXT."
            );
        }
    }

    /**
     * Validates original filename extension (secondary check after MIME validation).
     * @throws IllegalArgumentException if extension is not allowed
     */
    public static void validateExtension(String originalFilename) {
        String ext = getExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException(
                "File extension not allowed: '" + ext + "'. Allowed: .pdf, .docx, .txt"
            );
        }
    }

    /**
     * Validates file size against the 50 MB limit.
     * @throws IllegalArgumentException if size exceeds limit
     */
    public static void validateSize(long fileSizeBytes) {
        if (fileSizeBytes > MAX_FILE_SIZE_BYTES) {
            long mb = fileSizeBytes / (1024 * 1024);
            throw new IllegalArgumentException(
                "File too large: " + mb + " MB. Maximum allowed: 50 MB."
            );
        }
        if (fileSizeBytes <= 0) {
            throw new IllegalArgumentException("Empty file — nothing to upload.");
        }
    }

    // ── Storage ───────────────────────────────────────────────────

    /**
     * Saves an uploaded file to the upload directory using a UUID-based name.
     * Creates the upload directory if it does not exist.
     *
     * @param inputStream    Multipart file data
     * @param originalName   Original filename (used only to extract extension)
     * @param uploadDir      Absolute path of the target directory (from properties)
     * @return               StoredFile record with UUID filename and absolute path
     * @throws IOException   If the file cannot be written
     */
    public static StoredFile saveFile(InputStream inputStream,
                                      String originalName,
                                      String uploadDir) throws IOException {

        String ext        = getExtension(originalName);
        String storedName = UUID.randomUUID() + ext;
        Path   uploadPath = Paths.get(uploadDir);
        Path   targetPath = uploadPath.resolve(storedName);

        // Create directory tree if absent
        Files.createDirectories(uploadPath);

        long bytesWritten = Files.copy(inputStream, targetPath,
                                       StandardCopyOption.REPLACE_EXISTING);

        log.info("Saved uploaded file: {} ({} bytes)", storedName, bytesWritten);

        return new StoredFile(storedName, targetPath.toAbsolutePath().toString(), bytesWritten);
    }

    /**
     * Deletes a stored file from disk.
     * Logs a warning if the file does not exist but does NOT throw.
     */
    public static void deleteFile(String absolutePath) {
        if (absolutePath == null || absolutePath.isBlank()) return;
        try {
            Path path = Paths.get(absolutePath);
            boolean deleted = Files.deleteIfExists(path);
            if (deleted) {
                log.info("Deleted file: {}", absolutePath);
            } else {
                log.warn("File not found for deletion: {}", absolutePath);
            }
        } catch (IOException e) {
            log.error("Failed to delete file: {}", absolutePath, e);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────

    /**
     * Extracts the file extension from a filename, including the leading dot.
     * Returns ".bin" if no extension is found.
     */
    public static String getExtension(String filename) {
        if (filename == null || filename.isBlank()) return ".bin";
        int dot = filename.lastIndexOf('.');
        return (dot >= 0) ? filename.substring(dot).toLowerCase() : ".bin";
    }

    /**
     * Sanitises the original filename for safe display:
     * - Strips path separators (prevent path-traversal)
     * - Limits to 200 characters
     */
    public static String sanitiseFilename(String raw) {
        if (raw == null) return "unnamed";
        String name = raw.replaceAll("[/\\\\]", "_").trim();
        return name.length() > 200 ? name.substring(name.length() - 200) : name;
    }

    /**
     * Derives a display title from the original filename:
     * Removes extension, replaces underscores/hyphens with spaces.
     */
    public static String deriveTitle(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) return "Untitled";
        String name = originalFilename;
        int dot = name.lastIndexOf('.');
        if (dot > 0) name = name.substring(0, dot);
        return name.replaceAll("[_\\-]+", " ").trim();
    }

    // ── Inner DTO ──────────────────────────────────────────────────

    /**
     * Value object returned by saveFile() containing the stored file metadata.
     */
    public record StoredFile(String storedName, String absolutePath, long bytesWritten) {}
}
