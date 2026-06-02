package com.moments.momentos_backend.repository;

import com.moments.momentos_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * PURPOSE: Database access layer for User entities.
 * Spring Data JPA will auto-implement these methods based on their names.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
