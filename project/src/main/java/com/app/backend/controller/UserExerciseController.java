package com.app.backend.controller;

import com.app.backend.dto.response.ApiResponse;
import com.app.backend.service.UserExerciseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/exercises")
public class UserExerciseController {

    private final UserExerciseService service;

    public UserExerciseController(UserExerciseService service) {
        this.service = service;
    }

    @GetMapping("/get-user-code/{slug}")
    public ResponseEntity<ApiResponse<Object>> getUserCode(@PathVariable String slug, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(service.getUserCode(slug, auth.getName())));
    }

    @GetMapping("/get-user-exercises-completed")
    public ResponseEntity<ApiResponse<Object>> getCompleted(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(service.getCompletedExercises(auth.getName())));
    }

    @PostMapping("/save-user-code/{slug}")
    public ResponseEntity<ApiResponse<Void>> saveCode(
            @PathVariable String slug,
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        service.saveUserCode(slug, auth.getName(), body);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/set-exercise-user-status/{slug}")
    public ResponseEntity<ApiResponse<Void>> setStatus(
            @PathVariable String slug,
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        service.setStatus(slug, auth.getName(), body);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/set-exercise-user-viewed/{slug}")
    public ResponseEntity<ApiResponse<Void>> setViewed(@PathVariable String slug, Authentication auth) {
        service.setViewed(slug, auth.getName());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/set-exercise-user-completed/{slug}")
    public ResponseEntity<ApiResponse<Void>> setCompleted(
            @PathVariable String slug,
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        service.setCompleted(slug, auth.getName(), body);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
