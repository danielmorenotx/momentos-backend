package com.moments.momentos_backend.repository;

import com.moments.momentos_backend.model.Memory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemoryRepository extends JpaRepository<Memory, Long> {

    // Spring Data JPA automatically implements these based on method names
    List<Memory> findByTitleContainingIgnoreCase(String title);

    List<Memory> findAllByOrderByCreatedAtDesc();
}
