package com.app.backend.controller;

import com.app.backend.dto.response.ApiResponse;
import com.app.backend.service.UserExerciseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserProgressController {

    private final UserExerciseService service;

    public UserProgressController(UserExerciseService service) {
        this.service = service;
    }

    @GetMapping("/unlocked/exercises")
    public ResponseEntity<ApiResponse<Object>> getUnlocked(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(service.getUnlockedExercises(auth.getName())));
    }
}
