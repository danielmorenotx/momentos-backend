package com.moments.momentos_backend.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MemoryRequest {
    private String title;
    private String description;
    private String sight;
    private String sound;
    private String smell;
    private String taste;
    private String touch;
    private LocalDateTime occurredAt;

    // List of names (strings) that will be resolved to Person entities
    private List<String> peopleInvolved;
}
