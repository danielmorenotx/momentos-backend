package com.moments.momentos_backend.service;

import com.moments.momentos_backend.model.Memory;
import com.moments.momentos_backend.model.Person;
import com.moments.momentos_backend.model.User;
import com.moments.momentos_backend.repository.MemoryRepository;
import com.moments.momentos_backend.repository.PersonRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final PersonRepository personRepository;

    public MemoryService(MemoryRepository memoryRepository, PersonRepository personRepository) {
        this.memoryRepository = memoryRepository;
        this.personRepository = personRepository;
    }

    // Get all memories for a specific user
    public List<Memory> getAllMemoriesForUser(User user) {
        return memoryRepository.findByUserOrderByCreatedAtDesc(user);
    }

    // Get a specific memory, only if it belongs to the user
    public Optional<Memory> getMemoryByIdForUser(Long id, User user) {
        return memoryRepository.findByIdAndUser(id, user);
    }

    // Create a memory linked to the user
    public Memory createMemory(Memory memory, List<String> peopleNames, User user) {
        memory.setUser(user);
        Set<Person> people = resolvePeople(peopleNames);
        memory.setPeopleInvolved(people);
        return memoryRepository.save(memory);
    }

    // Update a memory, only if it belongs to the user
    public Optional<Memory> updateMemory(Long id, Memory updatedMemory, List<String> peopleNames, User user) {
        return memoryRepository.findByIdAndUser(id, user)
                .map(existing -> {
                    existing.setTitle(updatedMemory.getTitle());
                    existing.setDescription(updatedMemory.getDescription());
                    existing.setSight(updatedMemory.getSight());
                    existing.setSound(updatedMemory.getSound());
                    existing.setSmell(updatedMemory.getSmell());
                    existing.setTaste(updatedMemory.getTaste());
                    existing.setTouch(updatedMemory.getTouch());
                    existing.setOccurredAt(updatedMemory.getOccurredAt());
                    existing.setPeopleInvolved(resolvePeople(peopleNames));
                    return memoryRepository.save(existing);
                });
    }

    // Delete a memory, only if it belongs to the user
    public boolean deleteMemory(Long id, User user) {
        Optional<Memory> memory = memoryRepository.findByIdAndUser(id, user);
        if (memory.isPresent()) {
            memoryRepository.delete(memory.get());
            return true;
        }
        return false;
    }

    // Search memories by title for a specific user
    public List<Memory> searchByTitle(String title, User user) {
        return memoryRepository.findByUserAndTitleContainingIgnoreCase(user, title);
    }

    /**
     * Resolves a list of person names to Person entities.
     */
    private Set<Person> resolvePeople(List<String> names) {
        Set<Person> peopleInvolved = new HashSet<>();

        if (names == null || names.isEmpty()) {
            return peopleInvolved;
        }

        for (String name : names) {
            Person person = personRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> personRepository.save(new Person(name)));

            peopleInvolved.add(person);
        }

        return peopleInvolved;
    }
}
