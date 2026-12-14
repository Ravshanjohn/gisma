package com.app.backend.service;

import java.util.List;
import java.util.Map;

public interface ExerciseService {
    Map<String, Object> getBySlug(String slug);
    List<Map<String, Object>> getAll();
    Object getTestCase(String slug);
    Object getSignature(String slug);
    Object getInitialCode(String slug, String languageId, String userId);
    Object getLanguages(String slug);
    void recordEvent(String slug, String userId, int languageId, String reason, String code);
    Object create(Map<String, Object> payload);
    List<Map<String, Object>> getMaps();
    List<Map<String, Object>> getMapExercises();
}
