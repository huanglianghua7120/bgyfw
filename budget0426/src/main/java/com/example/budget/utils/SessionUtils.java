package com.example.budget.utils;

import com.example.budget.entity.user.User;
import com.example.budget.service.RedisSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class SessionUtils {

    private static RedisSessionService redisSessionService;

    @Autowired
    public SessionUtils(RedisSessionService redisSessionService) {
        SessionUtils.redisSessionService = redisSessionService;
    }

    public static User getCurrentUser(String token) {
        if (token == null || token.isEmpty()) {
            return null;
        }
        return redisSessionService.getUserByToken(token);
    }

    public static String getCurrentUsername(String token) {
        User user = getCurrentUser(token);
        return user != null ? user.getUsername() : null;
    }

    public static String getCurrentUserName(String token) {
        User user = getCurrentUser(token);
        return user != null ? user.getName() : null;
    }

    public static boolean isLoggedIn(String token) {
        return getCurrentUser(token) != null;
    }

    public static Long getCurrentUserId(String token) {
        User user = getCurrentUser(token);
        return user != null ? user.getId() : null;
    }

    public static String getCurrentUserCode(String token) {
        User user = getCurrentUser(token);
        return user != null ? user.getCode() : null;
    }
}
