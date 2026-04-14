package com.ims.repository;

import com.ims.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by username.
     */
    Optional<User> findByUsername(String username);

    /**
     * Find a user by email address.
     */
    Optional<User> findByEmail(String email);

    /**
     * Find all users by active status.
     */
    List<User> findAllByIsActive(boolean isActive);

    /**
     * Check if a user exists by username.
     */
    boolean existsByUsername(String username);
}
