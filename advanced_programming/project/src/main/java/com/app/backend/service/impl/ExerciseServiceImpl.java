package com.app.backend.service.impl;

import com.app.backend.exception.AppException;
import com.app.backend.exception.ExerciseNotFoundException;
import com.app.backend.service.AbstractBaseService;
import com.app.backend.service.ExerciseService;
import com.app.backend.supabase.SupabaseClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ExerciseServiceImpl extends AbstractBaseService implements ExerciseService {

    private final SupabaseClient supabase;

    public ExerciseServiceImpl(SupabaseClient supabase) {
        super(ExerciseServiceImpl.class);
        this.supabase = supabase;
    }

    @Override
    public Map<String, Object> getBySlug(String slug) {
        Map<String, Object> row = supabase.from("exercise").select("*").eq("slug", slug).maybeSingle();
        if (row == null) throw new ExerciseNotFoundException();
        return row;
    }

    @Override
    public List<Map<String, Object>> getAll() {
        return supabase.from("exercise").select("*").order("position", true).execute();
    }

    @Override
    public Object getTestCase(String slug) {
        Object data = supabase.rpc("get_exercise_test_case")
                .execute(Map.of("param_exercise_slug", slug));
        if (data == null) throw new ExerciseNotFoundException("Exercise test case not found");
        return data;
    }

    @Override
    public Object getSignature(String slug) {
        Object data = supabase.rpc("get_exercise_signature")
                .execute(Map.of("param_exercise_slug", slug));
        if (data == null) throw new ExerciseNotFoundException("Exercise signature not found");
        return data;
    }

    @Override
    public Object getInitialCode(String slug, String languageId, String userId) {
        Object data = supabase.rpc("get_exercise_initial_code")
                .execute(Map.of(
                        "param_exercise_slug", slug,
                        "param_language_id",   languageId,
                        "param_user_id",       userId
                ));
        if (data == null) throw new ExerciseNotFoundException("Initial code not found");
        return data;
    }

    @Override
    public Object getLanguages(String slug) {
        Object data = supabase.rpc("get_exercise_languages")
                .execute(Map.of("param_exercise_slug", slug));
        if (data == null) throw new ExerciseNotFoundException("Exercise languages not found");
        return data;
    }

    @Override
    public void recordEvent(String slug, String userId, int languageId, String reason, String code) {
        supabase.rpc("record_user_exercise_event").execute(Map.of(
                "param_user_id",       userId,
                "param_exercise_slug", slug,
                "param_language_id",   languageId,
                "param_reason",        reason,
                "param_code",          code
        ));
    }

    @Override
    public Object create(Map<String, Object> payload) {
        Object data = supabase.rpc("create_exercise").execute(Map.of("payload", payload));
        if (data == null) throw new AppException(500, "exercise_creation_failed", "Exercise creation failed");
        return data;
    }

    @Override
    public List<Map<String, Object>> getMaps() {
        return supabase.from("maps").select("*").execute();
    }

    @Override
    public List<Map<String, Object>> getMapExercises() {
        return supabase.from("maps").select("id,exercises_id").execute();
    }
}
