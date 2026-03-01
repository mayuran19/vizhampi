package com.vizhampi.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    @GetMapping("/profile")
    public ResponseEntity<Map<String, String>> getProfile(Authentication authentication) {
        String username = authentication.getName();
        // TODO: Implement with JOOQ - fetch user profile
        return ResponseEntity.ok(Map.of(
            "username", username,
            "message", "User profile endpoint - TODO: implement with JOOQ"
        ));
    }

    @GetMapping("/submissions")
    public ResponseEntity<Map<String, String>> getUserSubmissions(Authentication authentication) {
        // TODO: Implement with JOOQ - fetch user's own submissions
        return ResponseEntity.ok(Map.of("message", "User submissions endpoint - TODO: implement with JOOQ"));
    }

    @PostMapping("/events")
    public ResponseEntity<Map<String, String>> createEvent(Authentication authentication) {
        // TODO: Implement with JOOQ - create event submission
        return ResponseEntity.ok(Map.of("message", "Create event endpoint - TODO: implement with JOOQ"));
    }
}
