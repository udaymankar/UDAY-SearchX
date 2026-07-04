package com.udaysearchx.dao;

import com.udaysearchx.models.User;

import java.util.List;
import java.util.Optional;

/**
 * UserDAO — Data access contract for the `users` table.
 * Implementation: dao.impl.UserDAOImpl
 */
public interface UserDAO {

    /** Persist a new user and return the generated user_id. */
    long save(User user);

    /** Find by primary key. */
    Optional<User> findById(long id);

    /** Find by username — used for login lookup. */
    Optional<User> findByUsername(String username);

    /** Find by email — used for registration duplicate check. */
    Optional<User> findByEmail(String email);

    /** Return all users ordered by creation date (admin use). */
    List<User> findAll();

    /** Update an existing user record. */
    boolean update(User user);

    /** Soft-delete: set is_active = false. */
    boolean deactivate(long id);
}
