package com.udaysearchx.controllers;

import com.udaysearchx.config.AppConfig;
import com.udaysearchx.models.User;
import com.udaysearchx.services.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * AuthController — Handles all authentication HTTP endpoints.
 *
 *   GET  /login      → show login form
 *   POST /login      → authenticate, create session, redirect to /search
 *   GET  /register   → show registration form
 *   POST /register   → create account, redirect to /login?registered=true
 *   GET  /logout     → invalidate session, redirect to /login
 */
@WebServlet(name = "AuthController",
            urlPatterns = {"/login", "/register", "/logout"})
public class AuthController extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private AuthService authService;

    @Override
    public void init() {
        this.authService = new AuthService();
    }

    // ── GET ───────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        switch (req.getServletPath()) {

            case "/login" -> {
                // Redirect already-logged-in users away from login page
                if (isLoggedIn(req)) {
                    resp.sendRedirect(req.getContextPath() + "/search");
                    return;
                }
                forward(req, resp, "/WEB-INF/jsp/auth/login.jsp");
            }

            case "/register" -> {
                if (isLoggedIn(req)) {
                    resp.sendRedirect(req.getContextPath() + "/search");
                    return;
                }
                forward(req, resp, "/WEB-INF/jsp/auth/register.jsp");
            }

            case "/logout" -> handleLogout(req, resp);

            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ── POST ──────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        switch (req.getServletPath()) {
            case "/login"    -> handleLogin(req, resp);
            case "/register" -> handleRegister(req, resp);
            default          -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ── Handlers ──────────────────────────────────────────────────

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            User user = authService.login(username, password);

            // Invalidate any existing session (session fixation prevention)
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) oldSession.invalidate();

            // Create new session and store user identity
            HttpSession session = req.getSession(true);
            session.setAttribute(AppConfig.SESSION_USER_ID,  user.getId());
            session.setAttribute(AppConfig.SESSION_USERNAME, user.getUsername());
            session.setAttribute(AppConfig.SESSION_ROLE,     user.getRole());

            log.info("Session created for user='{}' id={}", user.getUsername(), user.getId());
            resp.sendRedirect(req.getContextPath() + "/search");

        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("username", username); // pre-fill username field
            forward(req, resp, "/WEB-INF/jsp/auth/login.jsp");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {

        String username        = req.getParameter("username");
        String email           = req.getParameter("email");
        String password        = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        try {
            authService.register(username, email, password, confirmPassword);
            // Redirect to login with a success flag so login.jsp shows the banner
            resp.sendRedirect(req.getContextPath() + "/login?registered=true");

        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", e.getMessage());
            // Re-populate safe form fields (never re-fill passwords)
            req.setAttribute("username", username);
            req.setAttribute("email",    email);
            forward(req, resp, "/WEB-INF/jsp/auth/register.jsp");
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        HttpSession session = req.getSession(false);
        if (session != null) {
            log.info("User '{}' logged out", session.getAttribute(AppConfig.SESSION_USERNAME));
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?logout=true");
    }

    // ── Private helpers ───────────────────────────────────────────

    private boolean isLoggedIn(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute(AppConfig.SESSION_USER_ID) != null;
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String path)
            throws ServletException, IOException {
        req.getRequestDispatcher(path).forward(req, resp);
    }
}
