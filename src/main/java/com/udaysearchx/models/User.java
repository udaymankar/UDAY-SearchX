package com.udaysearchx.models;

import java.time.LocalDateTime;

/**
 * User — Domain model representing a registered account.
 * Maps to the `users` table in MySQL.
 */
public class User {

    private Long          id;
    private String        username;
    private String        email;
    private String        passwordHash;
    private String        role;            // ADMIN | USER
    private boolean       active;
    private String        profilePicture;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public User() {}

    // ── Getters & Setters ──────────────────────────────────────────

    public Long getId()                       { return id; }
    public void setId(Long id)                { this.id = id; }

    public String getUsername()               { return username; }
    public void setUsername(String username)  { this.username = username; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getPasswordHash()                         { return passwordHash; }
    public void setPasswordHash(String passwordHash)        { this.passwordHash = passwordHash; }

    public String getRole()                   { return role; }
    public void setRole(String role)          { this.role = role; }

    public boolean isActive()                 { return active; }
    public void setActive(boolean active)     { this.active = active; }

    public String getProfilePicture()                           { return profilePicture; }
    public void setProfilePicture(String profilePicture)        { this.profilePicture = profilePicture; }

    public LocalDateTime getCreatedAt()                             { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)               { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                             { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)               { this.updatedAt = updatedAt; }

    // ── Convenience helpers ────────────────────────────────────────

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    /** Returns display-safe username initial (for avatars). */
    public String getInitial() {
        return (username != null && !username.isBlank())
            ? String.valueOf(username.charAt(0)).toUpperCase()
            : "?";
    }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role='" + role + "'}";
    }
}
