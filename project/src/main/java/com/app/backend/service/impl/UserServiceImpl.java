package com.app.backend.service.impl;

import com.app.backend.exception.AppException;
import com.app.backend.service.AbstractBaseService;
import com.app.backend.service.UserService;
import com.app.backend.supabase.SupabaseClient;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends AbstractBaseService implements UserService {

    private final SupabaseClient supabase;

    public UserServiceImpl(SupabaseClient supabase) {
        super(UserServiceImpl.class);
        this.supabase = supabase;
    }

    @Override
    public Map<String, Object> updateProfile(String userId, Map<String, Object> updates) {
        if (updates.isEmpty()) {
            throw new AppException(400, "no_updates", "At least one profile field is required");
        }
        return supabase.from("users")
                .select("id,first_name,last_name,email,avatar,balance,is_verified,created_at")
                .eq("id", userId)
                .update(updates);
    }

    @Override
    public Object buyMap(String userId, Map<String, Object> payload) {
        return supabase.rpc("subscribe_to_map").execute(Map.of(
                "p_user_id",    userId,
                "p_map_id",     payload.get("map_id"),
                "p_price",      payload.get("price"),
                "p_expires_at", payload.get("p_expires_at")
        ));
    }

    @Override
    public Object getSubscribedMaps(String userId) {
        return supabase.from("map_subscription").select("*").eq("user_id", userId).execute();
    }

    @Override
    public Map<String, Object> topUpBalance(String userId, double amount) {
        Map<String, Object> user = supabase.from("users")
                .select("balance")
                .eq("id", userId)
                .maybeSingle();
        if (user == null) throw new AppException(400, "user_fetch_failed", "Failed to fetch user balance");

        double newBalance = ((Number) user.getOrDefault("balance", 0)).doubleValue() + amount;
        return supabase.from("users")
                .select("balance")
                .eq("id", userId)
                .update(Map.of("balance", newBalance));
    }
}
