package com.moments.momentos_backend.repository;

import com.moments.momentos_backend.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {

    // For autocomplete: find people whose names contain the search term
    List<Person> findByNameContainingIgnoreCase(String name);

    // Find exact match (for checking if person already exists)
    Optional<Person> findByNameIgnoreCase(String name);
}
