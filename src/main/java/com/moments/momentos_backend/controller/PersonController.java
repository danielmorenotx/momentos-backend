package com.moments.momentos_backend.controller;

import com.moments.momentos_backend.model.Person;
import com.moments.momentos_backend.repository.PersonRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/people")
public class PersonController {

    private final PersonRepository personRepository;

    public PersonController(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    // GET /api/people - Get all people (for debugging)
    @GetMapping
    public List<Person> getAllPeople() {
        return personRepository.findAll();
    }

    // GET /api/people/autocomplete?query=jo - Autocomplete search
    @GetMapping("/autocomplete")
    public List<String> autocomplete(@RequestParam String query) {
        return personRepository.findByNameContainingIgnoreCase(query)
                .stream()
                .map(Person::getName)
                .toList();
    }
}
