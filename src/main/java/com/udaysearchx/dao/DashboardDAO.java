package com.udaysearchx.dao;

import com.udaysearchx.models.DashboardStats;

/**
 * DashboardDAO — Aggregate statistics queries for the dashboard page.
 * Consolidates multiple COUNT and SUM queries in one place.
 * Implementation: dao.impl.DashboardDAOImpl
 */
public interface DashboardDAO {

    /**
     * Returns aggregate stats for a specific user in a single DB round-trip.
     * Queries: documents count, indexed count, search_history count,
     *          bookmarks count, total file size sum.
     */
    DashboardStats getStatsByUserId(long userId);
}
