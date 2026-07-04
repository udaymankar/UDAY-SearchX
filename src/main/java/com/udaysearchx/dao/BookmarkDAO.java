package com.udaysearchx.dao;

import com.udaysearchx.models.Bookmark;

import java.util.List;
import java.util.Optional;

/**
 * BookmarkDAO — Data access contract for the `bookmarks` table.
 * Implementation: dao.impl.BookmarkDAOImpl
 */
public interface BookmarkDAO {

    /** Persist a new bookmark; returns the generated bookmark_id. */
    long save(Bookmark bookmark);

    /** Find by PK. */
    Optional<Bookmark> findById(long bookmarkId);

    /**
     * Returns all bookmarks for a user with joined document details,
     * ordered by creation date descending.
     */
    List<Bookmark> findByUserId(long userId);

    /**
     * Returns the most recent N bookmarks for a user.
     * Used on the dashboard widget.
     */
    List<Bookmark> findRecentByUserId(long userId, int limit);

    /** Delete a bookmark by ID. */
    boolean delete(long bookmarkId);

    /** Returns true if the user has already bookmarked this document. */
    boolean existsByUserAndDocument(long userId, long documentId);

    /** Count of all bookmarks for a user. */
    int countByUserId(long userId);
}
