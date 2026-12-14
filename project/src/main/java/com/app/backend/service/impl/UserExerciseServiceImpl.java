package com.app.backend.service.impl;

import com.app.backend.service.AbstractBaseService;
import com.app.backend.service.UserExerciseService;
import com.app.backend.supabase.SupabaseClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserExerciseServiceImpl extends AbstractBaseService implements UserExerciseService {

    private final SupabaseClient supabase;

    public UserExerciseServiceImpl(SupabaseClient supabase) {
        super(UserExerciseServiceImpl.class);
        this.supabase = supabase;
    }

    @Override
    public Object getUserCode(String slug, String userId) {
        return supabase.rpc("get_user_code").execute(Map.of(
                "param_exercise_slug", slug,
                "param_user_id", userId
        ));
    }

    @Override
    public List<Map<String, Object>> getCompletedExercises(String userId) {
        return supabase.from("user_exercises")
                .select("*")
                .eq("user_id", userId)
                .eq("status", "completed")
                .execute();
    }

    @Override
    public void saveUserCode(String slug, String userId, Map<String, Object> payload) {
        supabase.rpc("save_user_code").execute(Map.of(
                "param_exercise_slug", slug,
                "param_user_id", userId,
                "param_payload", payload
        ));
    }

    @Override
    public void setStatus(String slug, String userId, Map<String, Object> payload) {
        supabase.rpc("set_exercise_user_status").execute(Map.of(
                "param_exercise_slug", slug,
                "param_user_id", userId,
                "param_payload", payload
        ));
    }

    @Override
    public void setViewed(String slug, String userId) {
        supabase.rpc("set_exercise_user_viewed").execute(Map.of(
                "param_exercise_slug", slug,
                "param_user_id", userId
        ));
    }

    @Override
    public void setCompleted(String slug, String userId, Map<String, Object> payload) {
        supabase.rpc("set_exercise_user_completed").execute(Map.of(
                "param_exercise_slug", slug,
                "param_user_id", userId,
                "param_payload", payload
        ));
    }

    @Override
    public Object getUnlockedExercises(String userId) {
        return supabase.from("exercise_unlocked").select("*").eq("user_id", userId).execute();
    }

    @Override
    public Object getSubscribedMaps(String userId) {
        return supabase.from("map_subscription").select("*").eq("user_id", userId).execute();
    }
}
