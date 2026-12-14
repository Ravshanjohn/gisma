package com.app.backend.service;

import java.util.Map;

public interface UserService {
    Map<String, Object> updateProfile(String userId, Map<String, Object> updates);
    Object buyMap(String userId, Map<String, Object> payload);
    Object getSubscribedMaps(String userId);
    Map<String, Object> topUpBalance(String userId, double amount);
}
