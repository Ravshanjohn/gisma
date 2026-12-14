package com.app.backend.service;

import java.util.List;
import java.util.Map;

public interface UserExerciseService {
    Object getUserCode(String slug, String userId);
    List<Map<String, Object>> getCompletedExercises(String userId);
    void saveUserCode(String slug, String userId, Map<String, Object> payload);
    void setStatus(String slug, String userId, Map<String, Object> payload);
    void setViewed(String slug, String userId);
    void setCompleted(String slug, String userId, Map<String, Object> payload);
    Object getUnlockedExercises(String userId);
    Object getSubscribedMaps(String userId);
}
