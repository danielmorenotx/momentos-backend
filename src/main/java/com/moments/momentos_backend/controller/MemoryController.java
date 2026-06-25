package com.moments.momentos_backend.controller;

import com.moments.momentos_backend.dto.MemoryRequest;
import com.moments.momentos_backend.model.Memory;
import com.moments.momentos_backend.model.User;
import com.moments.momentos_backend.repository.UserRepository;
import com.moments.momentos_backend.service.MemoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService memoryService;
    private final UserRepository userRepository;

    public MemoryController(MemoryService memoryService, UserRepository userRepository) {
        this.memoryService = memoryService;
        this.userRepository = userRepository;
    }

    /**
     * Extracts the current authenticated user from the security context.
     */
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // GET /api/memories - Get all memories for the current user
    @GetMapping
    public List<Memory> getAllMemories() {
        User currentUser = getCurrentUser();
        return memoryService.getAllMemoriesForUser(currentUser);
    }

    // GET /api/memories/{id} - Get a specific memory (only if it belongs to current user)
    @GetMapping("/{id}")
    public ResponseEntity<Memory> getMemoryById(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        return memoryService.getMemoryByIdForUser(id, currentUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/memories - Create a new memory for the current user
    @PostMapping
    public ResponseEntity<Memory> createMemory(@RequestBody MemoryRequest request) {
        User currentUser = getCurrentUser();
        Memory memory = mapRequestToMemory(request);
        List<String> peopleNames = request.getPeopleInvolved() != null
                ? request.getPeopleInvolved()
                : Collections.emptyList();

        Memory created = memoryService.createMemory(memory, peopleNames, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/memories/{id} - Update a memory (only if it belongs to current user)
    @PutMapping("/{id}")
    public ResponseEntity<Memory> updateMemory(@PathVariable Long id, @RequestBody MemoryRequest request) {
        User currentUser = getCurrentUser();
        Memory memory = mapRequestToMemory(request);
        List<String> peopleNames = request.getPeopleInvolved() != null
                ? request.getPeopleInvolved()
                : Collections.emptyList();

        return memoryService.updateMemory(id, memory, peopleNames, currentUser)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/memories/{id} - Delete a memory (only if it belongs to current user)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMemory(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        if (memoryService.deleteMemory(id, currentUser)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // GET /api/memories/search?title=keyword - Search current user's memories by title
    @GetMapping("/search")
    public List<Memory> searchMemories(@RequestParam String title) {
        User currentUser = getCurrentUser();
        return memoryService.searchByTitle(title, currentUser);
    }

    // Helper method to map request DTO to entity
    private Memory mapRequestToMemory(MemoryRequest request) {
        Memory memory = new Memory();
        memory.setTitle(request.getTitle());
        memory.setDescription(request.getDescription());
        memory.setSight(request.getSight());
        memory.setSound(request.getSound());
        memory.setSmell(request.getSmell());
        memory.setTaste(request.getTaste());
        memory.setTouch(request.getTouch());
        memory.setOccurredAt(request.getOccurredAt());
        return memory;
    }
}
