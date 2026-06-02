package com.moments.momentos_backend.controller;

import com.moments.momentos_backend.dto.MemoryRequest;
import com.moments.momentos_backend.model.Memory;
import com.moments.momentos_backend.service.MemoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService memoryService;

    public MemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    // GET /api/memories - Get all memories
    @GetMapping
    public List<Memory> getAllMemories() {
        return memoryService.getAllMemories();
    }

    // GET /api/memories/{id} - Get a specific memory
    @GetMapping("/{id}")
    public ResponseEntity<Memory> getMemoryById(@PathVariable Long id) {
        return memoryService.getMemoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/memories - Create a new memory
    @PostMapping
    public ResponseEntity<Memory> createMemory(@RequestBody MemoryRequest request) {
        Memory memory = mapRequestToMemory(request);
        List<String> peopleNames = request.getPeopleInvolved() != null
                ? request.getPeopleInvolved()
                : Collections.emptyList();

        Memory created = memoryService.createMemory(memory, peopleNames);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/memories/{id} - Update a memory
    @PutMapping("/{id}")
    public ResponseEntity<Memory> updateMemory(@PathVariable Long id, @RequestBody MemoryRequest request) {
        Memory memory = mapRequestToMemory(request);
        List<String> peopleNames = request.getPeopleInvolved() != null
                ? request.getPeopleInvolved()
                : Collections.emptyList();

        return memoryService.updateMemory(id, memory, peopleNames)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/memories/{id} - Delete a memory
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMemory(@PathVariable Long id) {
        if (memoryService.deleteMemory(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // GET /api/memories/search?title=keyword - Search memories by title
    @GetMapping("/search")
    public List<Memory> searchMemories(@RequestParam String title) {
        return memoryService.searchByTitle(title);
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
