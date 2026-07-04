package com.udaysearchx.filters;

import com.udaysearchx.config.AppConfig;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Set;

/**
 * AuthFilter — Guards all protected URLs by checking for an active session.
 *
 * Public URLs (bypass filter):
 *   /login, /register, /css/*, /js/*, /images/*
 *
 * Admin-only URL:
 *   /dashboard/admin — requires role = ADMIN
 *
 * All other mapped URLs require a valid session (userId attribute present).
 */
@WebFilter(filterName = "AuthFilter", urlPatterns = "/*")
public class AuthFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(AuthFilter.class);

    /** Exact public URL paths — no session required. */
    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/login",
        "/register"
    );

    /** Static asset prefixes — always public. */
    private static final Set<String> STATIC_PREFIXES = Set.of(
        "/css/",
        "/js/",
        "/images/"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String contextPath = req.getContextPath();
        String requestPath = req.getRequestURI().substring(contextPath.length());

        // ── Always allow: public paths and static assets ──────────
        if (isPublicPath(requestPath)) {
            chain.doFilter(request, response);
            return;
        }

        // ── Session check ─────────────────────────────────────────
        HttpSession session = req.getSession(false);
        Long userId = (session != null)
                      ? (Long) session.getAttribute(AppConfig.SESSION_USER_ID)
                      : null;

        if (userId == null) {
            log.debug("Unauthenticated request to '{}' — redirecting to /login", requestPath);
            resp.sendRedirect(contextPath + "/login");
            return;
        }

        // ── Admin-only guard ──────────────────────────────────────
        if (requestPath.startsWith("/dashboard/admin")) {
            String role = (String) session.getAttribute(AppConfig.SESSION_ROLE);
            if (!AppConfig.ROLE_ADMIN.equalsIgnoreCase(role)) {
                log.warn("Non-admin user id={} attempted to access '{}'", userId, requestPath);
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                               "You do not have permission to access this page.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    // ── Private helpers ───────────────────────────────────────────

    private boolean isPublicPath(String path) {
        if (PUBLIC_PATHS.contains(path)) return true;
        return STATIC_PREFIXES.stream().anyMatch(path::startsWith);
    }
}
