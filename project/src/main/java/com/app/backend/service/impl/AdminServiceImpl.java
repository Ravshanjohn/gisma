package com.app.backend.service.impl;

import com.app.backend.service.AbstractBaseService;
import com.app.backend.supabase.SupabaseClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AdminServiceImpl extends AbstractBaseService {

    private final SupabaseClient supabase;

    public AdminServiceImpl(SupabaseClient supabase) {
        super(AdminServiceImpl.class);
        this.supabase = supabase;
    }

    public List<Map<String, Object>> getExercises() {
        return supabase.from("exercise").select("*").execute();
    }

    public List<Map<String, Object>> getMaps() {
        return supabase.from("maps").select("*").execute();
    }

    public Object getMapExercises(String mapId) {
        return supabase.rpc("get_map_exercises").execute(Map.of("param_map_id", mapId));
    }

    public void changeExerciseStatus(String exerciseId, String status) {
        supabase.from("exercise").eq("id", exerciseId).update(Map.of("status", status));
    }

    public void changeExerciseDifficulty(String exerciseId, String difficulty) {
        supabase.from("exercise").eq("id", exerciseId).update(Map.of("difficulty", difficulty));
    }

    public void toggleExerciseActive(String exerciseId, boolean active) {
        supabase.from("exercise").eq("id", exerciseId)
                .update(Map.of("status", active ? "available" : "pending"));
    }

    public void setExerciseXP(String exerciseId, int xp) {
        supabase.from("exercise").eq("id", exerciseId).update(Map.of("xp", xp));
    }

    public void addExerciseToMap(String mapId, String exerciseId) {
        supabase.rpc("add_exercise_to_map").execute(
                Map.of("param_map_id", mapId, "param_exercise_id", exerciseId));
    }

    public void removeExerciseFromMap(String mapId, String exerciseId) {
        supabase.rpc("remove_exercise_from_map").execute(
                Map.of("param_map_id", mapId, "param_exercise_id", exerciseId));
    }
}
