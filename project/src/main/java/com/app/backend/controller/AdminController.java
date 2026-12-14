package com.app.backend.controller;

import com.app.backend.dto.response.ApiResponse;
import com.app.backend.service.impl.AdminServiceImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminServiceImpl adminService;

    public AdminController(AdminServiceImpl adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/exercises")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getExercises() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getExercises()));
    }

    @GetMapping("/maps")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMaps() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getMaps()));
    }

    @GetMapping("/map/{mapId}/exercises")
    public ResponseEntity<ApiResponse<Object>> getMapExercises(@PathVariable String mapId) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getMapExercises(mapId)));
    }

    @PostMapping("/map/{mapId}/exercise/{exerciseId}")
    public ResponseEntity<ApiResponse<Void>> addExerciseToMap(
            @PathVariable String mapId, @PathVariable String exerciseId) {
        adminService.addExerciseToMap(mapId, exerciseId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @DeleteMapping("/map/{mapId}/exercise/{exerciseId}")
    public ResponseEntity<ApiResponse<Void>> removeExerciseFromMap(
            @PathVariable String mapId, @PathVariable String exerciseId) {
        adminService.removeExerciseFromMap(mapId, exerciseId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/exercise/{exerciseId}/status")
    public ResponseEntity<ApiResponse<Void>> changeStatus(
            @PathVariable String exerciseId, @RequestBody Map<String, String> body) {
        adminService.changeExerciseStatus(exerciseId, body.get("status"));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/exercise/{exerciseId}/difficulty")
    public ResponseEntity<ApiResponse<Void>> changeDifficulty(
            @PathVariable String exerciseId, @RequestBody Map<String, String> body) {
        adminService.changeExerciseDifficulty(exerciseId, body.get("difficulty"));
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/exercise/{exerciseId}")
    public ResponseEntity<ApiResponse<Void>> toggleActive(
            @PathVariable String exerciseId, @RequestBody Map<String, Object> body) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        adminService.toggleExerciseActive(exerciseId, active);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PatchMapping("/exercise/{exerciseId}/xp")
    public ResponseEntity<ApiResponse<Void>> setXp(
            @PathVariable String exerciseId, @RequestBody Map<String, Object> body) {
        int xp = ((Number) body.get("xp")).intValue();
        adminService.setExerciseXP(exerciseId, xp);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
