package com.moments.momentos_backend.repository;

import com.moments.momentos_backend.model.Memory;
import com.moments.momentos_backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemoryRepository extends JpaRepository<Memory, Long> {

    // Find all memories for a specific user, ordered by newest first
    List<Memory> findByUserOrderByCreatedAtDesc(User user);

    // Find a specific memory by ID, but only if it belongs to the user
    Optional<Memory> findByIdAndUser(Long id, User user);

    // Search memories by title for a specific user
    List<Memory> findByUserAndTitleContainingIgnoreCase(User user, String title);
}
