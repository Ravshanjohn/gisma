package com.app.backend.service;

import java.util.List;
import java.util.Map;

public interface GameService {
    List<Map<String, Object>> getAllActiveGames();
    Map<String, Object> getBySlug(String slug);
    Object getLeaderboard();
    Object findUserScore(String userId);
    Object getUserBalance(String userId);
    void setUserScore(String userId, Map<String, Object> payload);
    void updateUserBalance(String userId, Map<String, Object> payload);
}
