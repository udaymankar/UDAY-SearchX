package com.udaysearchx.dao.impl;

import com.udaysearchx.config.DBConnectionPool;
import com.udaysearchx.dao.UserDAO;
import com.udaysearchx.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * UserDAOImpl — JDBC implementation of UserDAO for MySQL 8.
 *
 * All queries use PreparedStatement — no string concatenation in SQL.
 * All connections are obtained from HikariCP and closed via try-with-resources.
 */
public class UserDAOImpl implements UserDAO {

    private static final Logger log = LoggerFactory.getLogger(UserDAOImpl.class);

    // ── SQL Constants ──────────────────────────────────────────────

    private static final String SQL_INSERT =
        "INSERT INTO users (username, email, password_hash, role, is_active) " +
        "VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_FIND_BY_ID =
        "SELECT * FROM users WHERE user_id = ?";

    private static final String SQL_FIND_BY_USERNAME =
        "SELECT * FROM users WHERE username = ?";

    private static final String SQL_FIND_BY_EMAIL =
        "SELECT * FROM users WHERE email = ?";

    private static final String SQL_FIND_ALL =
        "SELECT * FROM users ORDER BY created_at DESC";

    private static final String SQL_UPDATE =
        "UPDATE users SET username = ?, email = ?, password_hash = ?, " +
        "role = ?, is_active = ?, profile_picture = ? " +
        "WHERE user_id = ?";

    private static final String SQL_DEACTIVATE =
        "UPDATE users SET is_active = 0 WHERE user_id = ?";

    // ── CRUD Operations ────────────────────────────────────────────

    @Override
    public long save(User user) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT,
                                        Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            ps.setBoolean(5, user.isActive());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    user.setId(id);
                    log.info("User saved — id={}, username={}", id, user.getUsername());
                    return id;
                }
            }
            throw new RuntimeException("INSERT into users returned no generated key.");

        } catch (SQLException e) {
            log.error("Failed to save user '{}'", user.getUsername(), e);
            throw new RuntimeException("Database error while saving user.", e);
        }
    }

    @Override
    public Optional<User> findById(long id) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_ID)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            log.error("Failed to find user by id={}", id, e);
            throw new RuntimeException("Database error while finding user by id.", e);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_USERNAME)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            log.error("Failed to find user by username='{}'", username, e);
            throw new RuntimeException("Database error while finding user by username.", e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            log.error("Failed to find user by email='{}'", email, e);
            throw new RuntimeException("Database error while finding user by email.", e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) users.add(mapRow(rs));
            return users;

        } catch (SQLException e) {
            log.error("Failed to fetch all users", e);
            throw new RuntimeException("Database error while fetching all users.", e);
        }
    }

    @Override
    public boolean update(User user) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            ps.setBoolean(5, user.isActive());
            ps.setString(6, user.getProfilePicture());
            ps.setLong(7, user.getId());

            int rows = ps.executeUpdate();
            log.info("User updated — id={}, rows={}", user.getId(), rows);
            return rows > 0;

        } catch (SQLException e) {
            log.error("Failed to update user id={}", user.getId(), e);
            throw new RuntimeException("Database error while updating user.", e);
        }
    }

    @Override
    public boolean deactivate(long id) {
        try (Connection conn = DBConnectionPool.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DEACTIVATE)) {

            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            log.info("User deactivated — id={}", id);
            return rows > 0;

        } catch (SQLException e) {
            log.error("Failed to deactivate user id={}", id, e);
            throw new RuntimeException("Database error while deactivating user.", e);
        }
    }

    // ── Private Helpers ────────────────────────────────────────────

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("user_id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setActive(rs.getBoolean("is_active"));
        user.setProfilePicture(rs.getString("profile_picture"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) user.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) user.setUpdatedAt(updatedAt.toLocalDateTime());

        return user;
    }
}
