package com.moments.momentos_backend.service;

import com.moments.momentos_backend.model.Memory;
import com.moments.momentos_backend.model.Person;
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

    public List<Memory> getAllMemories() {
        return memoryRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Memory> getMemoryById(Long id) {
        return memoryRepository.findById(id);
    }

    public Memory createMemory(Memory memory, List<String> peopleNames) {
        Set<Person> people = resolvePeople(peopleNames);
        memory.setPeopleInvolved(people);
        return memoryRepository.save(memory);
    }

    public Optional<Memory> updateMemory(Long id, Memory updatedMemory, List<String> peopleNames) {
        return memoryRepository.findById(id)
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

    public boolean deleteMemory(Long id) {
        if (memoryRepository.existsById(id)) {
            memoryRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Memory> searchByTitle(String title) {
        return memoryRepository.findByTitleContainingIgnoreCase(title);
    }
}
