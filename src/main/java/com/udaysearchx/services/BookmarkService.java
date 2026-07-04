package com.udaysearchx.services;

import com.udaysearchx.dao.BookmarkDAO;
import com.udaysearchx.dao.impl.BookmarkDAOImpl;
import com.udaysearchx.models.Bookmark;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * BookmarkService — Business logic for bookmark creation, retrieval, and deletion.
 */
public class BookmarkService {

    private static final Logger log = LoggerFactory.getLogger(BookmarkService.class);
    private final BookmarkDAO bookmarkDAO;

    public BookmarkService() {
        this.bookmarkDAO = new BookmarkDAOImpl();
    }

    /**
     * Adds a document to a user's bookmarks.
     * Silently skips if already bookmarked (idempotent).
     */
    public Bookmark addBookmark(long userId, long documentId, String note) {
        if (bookmarkDAO.existsByUserAndDocument(userId, documentId)) {
            log.info("Bookmark already exists for userId={} docId={}", userId, documentId);
            throw new IllegalStateException("This document is already in your bookmarks.");
        }
        Bookmark b = new Bookmark();
        b.setUserId(userId);
        b.setDocumentId(documentId);
        b.setNote(note != null ? note.trim() : null);
        bookmarkDAO.save(b);
        return b;
    }

    /** Removes a bookmark. Validates ownership before deleting. */
    public void removeBookmark(long bookmarkId, long userId) {
        Optional<Bookmark> existing = bookmarkDAO.findById(bookmarkId);
        existing.ifPresent(b -> {
            if (!b.getUserId().equals(userId)) {
                throw new SecurityException("You do not own this bookmark.");
            }
            bookmarkDAO.delete(bookmarkId);
        });
    }

    public List<Bookmark> getBookmarksByUser(long userId) {
        return bookmarkDAO.findByUserId(userId);
    }

    public List<Bookmark> getRecentBookmarks(long userId, int limit) {
        return bookmarkDAO.findRecentByUserId(userId, limit);
    }

    public boolean isBookmarked(long userId, long documentId) {
        return bookmarkDAO.existsByUserAndDocument(userId, documentId);
    }
}
