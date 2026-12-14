package com.app.backend.controller;

import com.app.backend.dto.response.ApiResponse;
import com.app.backend.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping("/games")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllGames() {
        return ResponseEntity.ok(ApiResponse.ok(gameService.getAllActiveGames()));
    }

    @GetMapping("/games/slug/{slug}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.ok(gameService.getBySlug(slug)));
    }

    @GetMapping("/games/score/leaderboard")
    public ResponseEntity<ApiResponse<Object>> getLeaderboard() {
        return ResponseEntity.ok(ApiResponse.ok(gameService.getLeaderboard()));
    }

    @GetMapping("/games/find/score")
    public ResponseEntity<ApiResponse<Object>> findUserScore(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(gameService.findUserScore(auth.getName())));
    }

    @GetMapping("/user/balance")
    public ResponseEntity<ApiResponse<Object>> getUserBalance(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(gameService.getUserBalance(auth.getName())));
    }

    @PostMapping("/games/score")
    public ResponseEntity<ApiResponse<Void>> updateBalance(
            @RequestBody Map<String, Object> body, Authentication auth) {
        gameService.updateUserBalance(auth.getName(), body);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @PostMapping("/games/set/score")
    public ResponseEntity<ApiResponse<Void>> setScore(
            @RequestBody Map<String, Object> body, Authentication auth) {
        gameService.setUserScore(auth.getName(), body);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
