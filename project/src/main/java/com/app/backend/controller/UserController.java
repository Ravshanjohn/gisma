package com.app.backend.controller;

import com.app.backend.dto.response.ApiResponse;
import com.app.backend.exception.AppException;
import com.app.backend.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/update")
    public ResponseEntity<ApiResponse<Map<String, Object>>> update(
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        Map<String, Object> updates = new LinkedHashMap<>();
        if (body.containsKey("first_name")) updates.put("first_name", ((String) body.get("first_name")).trim());
        if (body.containsKey("last_name"))  updates.put("last_name",  ((String) body.get("last_name")).trim());
        return ResponseEntity.ok(ApiResponse.ok(userService.updateProfile(auth.getName(), updates)));
    }

    @PatchMapping("/buy/map")
    public ResponseEntity<ApiResponse<Object>> buyMap(
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(userService.buyMap(auth.getName(), body)));
    }

    @GetMapping("/subscribed/maps")
    public ResponseEntity<ApiResponse<Object>> getSubscribedMaps(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(userService.getSubscribedMaps(auth.getName())));
    }

    @PostMapping("/top-up/balance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> topUp(
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        Object rawAmount = body.get("amount");
        if (!(rawAmount instanceof Number) || ((Number) rawAmount).doubleValue() <= 0) {
            throw new AppException(400, "invalid_amount", "A positive amount is required");
        }
        double amount = ((Number) rawAmount).doubleValue();
        return ResponseEntity.ok(ApiResponse.ok(userService.topUpBalance(auth.getName(), amount)));
    }
}
