package com.app.backend.service.impl;

import com.app.backend.service.AbstractBaseService;
import com.app.backend.service.GameService;
import com.app.backend.supabase.SupabaseClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class GameServiceImpl extends AbstractBaseService implements GameService {

    private final SupabaseClient supabase;

    public GameServiceImpl(SupabaseClient supabase) {
        super(GameServiceImpl.class);
        this.supabase = supabase;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getAllActiveGames() {
        Object result = supabase.rpc("fetch_all_games_active").execute(Map.of());
        if (result instanceof List) return (List<Map<String, Object>>) result;
        return List.of();
    }

    @Override
    public Map<String, Object> getBySlug(String slug) {
        return supabase.from("games").select("*").eq("slug", slug).maybeSingle();
    }

    @Override
    public Object getLeaderboard() {
        return supabase.rpc("get_scores_by_difficulty").execute(Map.of());
    }

    @Override
    public Object findUserScore(String userId) {
        return supabase.from("game_scores").select("*").eq("user_id", userId).execute();
    }

    @Override
    public Object getUserBalance(String userId) {
        Map<String, Object> row = supabase.from("users").select("balance").eq("id", userId).maybeSingle();
        if (row == null) return 0;
        return row.getOrDefault("balance", 0);
    }

    @Override
    public void setUserScore(String userId, Map<String, Object> payload) {
        supabase.rpc("set_user_score").execute(Map.of(
                "param_user_id", userId,
                "param_payload", payload
        ));
    }

    @Override
    public void updateUserBalance(String userId, Map<String, Object> payload) {
        supabase.rpc("set_user_balance").execute(Map.of(
                "param_user_id", userId,
                "param_payload", payload
        ));
    }
}
