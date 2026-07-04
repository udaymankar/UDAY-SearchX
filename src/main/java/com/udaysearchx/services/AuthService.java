package com.udaysearchx.services;

import com.udaysearchx.dao.UserDAO;
import com.udaysearchx.dao.impl.UserDAOImpl;
import com.udaysearchx.models.User;
import com.udaysearchx.utils.PasswordUtil;
import com.udaysearchx.utils.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * AuthService — Business logic for user authentication and registration.
 *
 * Responsibilities:
 *   - Validate all inputs before touching the database
 *   - Enforce uniqueness constraints at the application layer
 *   - Hash passwords via PasswordUtil (BCrypt)
 *   - Verify credentials on login
 *   - Never expose raw database exceptions to the controller
 */
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAOImpl();
    }

    // ── Login ──────────────────────────────────────────────────────

    /**
     * Authenticates a user by username + raw password.
     *
     * @param username  Username submitted via login form
     * @param password  Plain-text password submitted via login form
     * @return The authenticated User object (never null)
     * @throws IllegalArgumentException if credentials are missing or invalid
     * @throws IllegalStateException    if the account is deactivated
     */
    public User login(String username, String password) {

        // ── Input presence check ──────────────────────────────────
        if (!ValidationUtil.isNotBlank(username) || !ValidationUtil.isNotBlank(password)) {
            throw new IllegalArgumentException("Username and password are required.");
        }

        // ── Lookup ────────────────────────────────────────────────
        Optional<User> found = userDAO.findByUsername(username.trim());
        if (found.isEmpty()) {
            // Vague message intentionally — do not reveal whether username exists
            throw new IllegalArgumentException("Invalid username or password.");
        }

        User user = found.get();

        // ── Account active check ──────────────────────────────────
        if (!user.isActive()) {
            throw new IllegalStateException("Your account has been deactivated. Please contact the administrator.");
        }

        // ── Password verification ─────────────────────────────────
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        log.info("Login successful — user='{}', role='{}'", user.getUsername(), user.getRole());
        return user;
    }

    // ── Register ───────────────────────────────────────────────────

    /**
     * Registers a new USER-role account after validating all fields.
     *
     * @param username        Desired username
     * @param email           User's email address
     * @param password        Chosen password (plain text)
     * @param confirmPassword Must match password exactly
     * @return The newly created and persisted User object
     * @throws IllegalArgumentException on any validation or uniqueness failure
     */
    public User register(String username, String email,
                         String password, String confirmPassword) {

        // ── Required fields ───────────────────────────────────────
        if (!ValidationUtil.isNotBlank(username) ||
            !ValidationUtil.isNotBlank(email)    ||
            !ValidationUtil.isNotBlank(password)) {
            throw new IllegalArgumentException("All fields are required.");
        }

        // ── Format validation ─────────────────────────────────────
        if (!ValidationUtil.isValidUsername(username)) {
            throw new IllegalArgumentException(
                "Username must be 3–50 characters and contain only letters, numbers, or underscores.");
        }

        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        // ── Uniqueness checks ─────────────────────────────────────
        if (userDAO.findByUsername(username.trim()).isPresent()) {
            throw new IllegalArgumentException("That username is already taken. Please choose another.");
        }

        if (userDAO.findByEmail(email.trim().toLowerCase()).isPresent()) {
            throw new IllegalArgumentException("An account with that email address already exists.");
        }

        // ── Build and persist ─────────────────────────────────────
        User newUser = new User();
        newUser.setUsername(username.trim());
        newUser.setEmail(email.trim().toLowerCase());
        newUser.setPasswordHash(PasswordUtil.hash(password));
        newUser.setRole("USER");
        newUser.setActive(true);

        long id = userDAO.save(newUser);
        newUser.setId(id);

        log.info("New account registered — username='{}', id={}", username, id);
        return newUser;
    }

    // ── Password Change ────────────────────────────────────────────

    /**
     * Changes a user's password after verifying their current password.
     *
     * @param userId          ID of the user requesting the change
     * @param currentPassword Current plain-text password for verification
     * @param newPassword     New plain-text password
     */
    public void changePassword(long userId, String currentPassword, String newPassword) {

        User user = userDAO.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (!PasswordUtil.verify(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("New password must be at least 8 characters.");
        }

        user.setPasswordHash(PasswordUtil.hash(newPassword));
        userDAO.update(user);
        log.info("Password changed for user id={}", userId);
    }
}
