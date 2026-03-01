package com.vizhampi.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/public")
public class PublicController {

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "Vizhampi API"
        ));
    }

    @GetMapping("/events")
    public ResponseEntity<Map<String, String>> getPublicEvents() {
        // TODO: Implement with JOOQ - fetch approved events
        return ResponseEntity.ok(Map.of("message", "Public events endpoint - TODO: implement with JOOQ"));
    }
}
