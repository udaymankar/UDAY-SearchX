package com.udaysearchx.controllers;

import com.udaysearchx.config.AppConfig;
import com.udaysearchx.models.Document;
import com.udaysearchx.services.DocumentService;
import com.udaysearchx.utils.FileUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * DocumentController — Handles document upload, listing, view, and delete.
 *
 *   GET  /documents            → list all documents for the logged-in user
 *   GET  /documents/upload     → show upload form
 *   POST /documents/upload     → process multipart file upload
 *   GET  /documents/view?id=N  → view document details
 *   POST /documents/delete     → delete a document (ownership-checked)
 *   GET  /documents/download?id=N → download document file
 */
@WebServlet(name = "DocumentController", urlPatterns = {
    "/documents", "/documents/upload", "/documents/view",
    "/documents/delete", "/documents/download"
})
@MultipartConfig(
    maxFileSize       = 52_428_800,    // 50 MB per file
    maxRequestSize    = 55_000_000,    // 55 MB total request
    fileSizeThreshold = 1_048_576      // 1 MB spill threshold
)
public class DocumentController extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    /** application.properties key for upload directory. */
    private static final String UPLOAD_DIR_PROP = "upload.dir";

    private DocumentService documentService;
    private String          uploadDir;

    @Override
    public void init() throws ServletException {
        this.documentService = new DocumentService();

        // Load upload directory from application.properties
        java.util.Properties props = new java.util.Properties();
        try (var is = getClass().getClassLoader()
                                .getResourceAsStream("application.properties")) {
            if (is != null) props.load(is);
        } catch (IOException e) {
            log.error("Failed to load application.properties", e);
        }
        this.uploadDir = props.getProperty(UPLOAD_DIR_PROP,
            System.getProperty("user.home") + "/udaysearchx-uploads");
        log.info("Upload directory: {}", uploadDir);
    }

    // ── GET ───────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        switch (req.getServletPath()) {
            case "/documents"          -> handleList(req, resp);
            case "/documents/upload"   -> showUploadForm(req, resp);
            case "/documents/view"     -> handleView(req, resp);
            case "/documents/download" -> handleDownload(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ── POST ──────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        switch (req.getServletPath()) {
            case "/documents/upload" -> handleUpload(req, resp);
            case "/documents/delete" -> handleDelete(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ── List Documents ────────────────────────────────────────────

    private void handleList(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        long userId = getSessionUserId(req);
        List<Document> docs = documentService.getDocumentsByUser(userId);

        req.setAttribute("documents",  docs);
        req.setAttribute("activePage", "documents");
        req.getRequestDispatcher("/WEB-INF/jsp/document/list.jsp")
           .forward(req, resp);
    }

    // ── Upload Form ───────────────────────────────────────────────

    private void showUploadForm(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("allowedTypes",
            java.util.List.of("PDF", "DOCX", "TXT"));
        req.setAttribute("maxSizeMb", 50);
        req.setAttribute("activePage", "upload");
        req.getRequestDispatcher("/WEB-INF/jsp/document/upload.jsp")
           .forward(req, resp);
    }

    // ── Handle Upload (POST) ──────────────────────────────────────

    private void handleUpload(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        long userId = getSessionUserId(req);
        Part filePart = req.getPart("file");

        if (filePart == null || filePart.getSize() == 0) {
            req.setAttribute("uploadError", "No file selected. Please choose a file.");
            req.setAttribute("activePage", "upload");
            req.getRequestDispatcher("/WEB-INF/jsp/document/upload.jsp")
               .forward(req, resp);
            return;
        }

        String originalName = extractFilename(filePart);
        String mimeType     = filePart.getContentType();
        long   fileSize     = filePart.getSize();

        try (InputStream inputStream = filePart.getInputStream()) {

            Document saved = documentService.uploadDocument(
                inputStream, originalName, mimeType, fileSize, userId, uploadDir
            );

            log.info("Upload successful: documentId={} userId={}", saved.getId(), userId);
            resp.sendRedirect(req.getContextPath()
                + "/documents?uploaded=true&docId=" + saved.getId());

        } catch (IllegalArgumentException e) {
            // Validation error — show user-friendly message
            req.setAttribute("uploadError", e.getMessage());
            req.setAttribute("activePage", "upload");
            req.getRequestDispatcher("/WEB-INF/jsp/document/upload.jsp")
               .forward(req, resp);

        } catch (Exception e) {
            log.error("Upload failed for userId={}", userId, e);
            req.setAttribute("uploadError",
                "Upload failed due to a server error. Please try again.");
            req.setAttribute("activePage", "upload");
            req.getRequestDispatcher("/WEB-INF/jsp/document/upload.jsp")
               .forward(req, resp);
        }
    }

    // ── View Document ─────────────────────────────────────────────

    private void handleView(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        long userId = getSessionUserId(req);
        long docId;
        try {
            docId = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid document ID.");
            return;
        }

        Optional<Document> doc = documentService.findByIdForUser(docId, userId);
        if (doc.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Document not found.");
            return;
        }

        req.setAttribute("document",   doc.get());
        req.setAttribute("activePage", "documents");
        req.getRequestDispatcher("/WEB-INF/jsp/document/view.jsp")
           .forward(req, resp);
    }

    // ── Delete Document ───────────────────────────────────────────

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        long userId = getSessionUserId(req);
        long docId;
        try {
            docId = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid document ID.");
            return;
        }

        boolean deleted = documentService.deleteDocument(docId, userId);

        if (deleted) {
            resp.sendRedirect(req.getContextPath() + "/documents?deleted=true");
        } else {
            resp.sendRedirect(req.getContextPath()
                + "/documents?error=delete_failed");
        }
    }

    // ── Download ──────────────────────────────────────────────────

    private void handleDownload(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        long userId = getSessionUserId(req);
        long docId;
        try {
            docId = Long.parseLong(req.getParameter("id"));
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid document ID.");
            return;
        }

        Optional<Document> opt = documentService.findByIdForUser(docId, userId);
        if (opt.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Document not found.");
            return;
        }

        Document doc = opt.get();
        java.io.File file = new java.io.File(doc.getUploadPath());
        if (!file.exists()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found on disk.");
            return;
        }

        resp.setContentType(doc.getFileType());
        resp.setHeader("Content-Disposition",
            "attachment; filename=\"" + doc.getOriginalName() + "\"");
        resp.setContentLengthLong(file.length());

        try (var fis = new java.io.FileInputStream(file)) {
            fis.transferTo(resp.getOutputStream());
        }
    }

    // ── Private helpers ───────────────────────────────────────────

    private long getSessionUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (Long) session.getAttribute(AppConfig.SESSION_USER_ID);
    }

    /**
     * Extracts the original filename from the Part's Content-Disposition header.
     * Falls back to "upload" if the header is missing.
     */
    private String extractFilename(Part part) {
        for (String cd : part.getHeader("content-disposition").split(";")) {
            cd = cd.trim();
            if (cd.startsWith("filename")) {
                String name = cd.substring(cd.indexOf('=') + 1).trim()
                                .replace("\"", "");
                return FileUtil.sanitiseFilename(
                    name.contains("\\") ? name.substring(name.lastIndexOf('\\') + 1) : name
                );
            }
        }
        return "upload";
    }
}
