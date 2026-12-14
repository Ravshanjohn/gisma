package com.app.backend.controller;

import com.app.backend.dto.response.ApiResponse;
import com.app.backend.service.ExerciseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping("/exercises/maps")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMapExercises() {
        return ResponseEntity.ok(ApiResponse.ok(exerciseService.getMapExercises()));
    }

    @GetMapping("/maps")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMaps() {
        return ResponseEntity.ok(ApiResponse.ok(exerciseService.getMaps()));
    }

    @GetMapping("/exercises")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllExercises() {
        return ResponseEntity.ok(ApiResponse.ok(exerciseService.getAll()));
    }

    @GetMapping("/exercises/{slug}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(exerciseService.getBySlug(slug)));
    }

    @GetMapping("/exercises/test-case/{slug}")
    public ResponseEntity<ApiResponse<Object>> getTestCase(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(exerciseService.getTestCase(slug)));
    }

    @GetMapping("/exercises/signature/{slug}")
    public ResponseEntity<ApiResponse<Object>> getSignature(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(exerciseService.getSignature(slug)));
    }

    @GetMapping("/exercises/get-exercise-languages/{slug}")
    public ResponseEntity<ApiResponse<Object>> getLanguages(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(exerciseService.getLanguages(slug)));
    }

    @GetMapping("/exercises/initial-code/{slug}")
    public ResponseEntity<ApiResponse<Object>> getInitialCode(
            @PathVariable String slug,
            @RequestParam("language_id") String languageId,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(
                exerciseService.getInitialCode(slug, languageId, auth.getName())));
    }

    @PostMapping("/exercises/record-exercise-event/{slug}")
    public ResponseEntity<ApiResponse<Void>> recordEvent(
            @PathVariable String slug,
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        exerciseService.recordEvent(
                slug, auth.getName(),
                ((Number) body.get("language_id")).intValue(),
                (String) body.get("reason"),
                (String) body.get("code"));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/exercises/create")
    public ResponseEntity<ApiResponse<Object>> create(
            @RequestBody Map<String, Object> payload) {
        return ResponseEntity.status(201).body(ApiResponse.ok(exerciseService.create(payload)));
    }
}
