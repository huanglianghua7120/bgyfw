package com.budget.security.service.impl;

import com.budget.security.config.BudgetSecurityProperties;
import com.budget.security.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class RedisSessionServiceImpl implements SessionService {

    private static final String SESSION_KEY_PREFIX = "budget:session:";
    private static final String USER_DATA_KEY_PREFIX = "budget:user:";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private BudgetSecurityProperties properties;

    @Override
    public boolean validateSession(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        String sessionKey = SESSION_KEY_PREFIX + token;
        Boolean hasKey = redisTemplate.hasKey(sessionKey);
        return hasKey != null && hasKey;
    }

    @Override
    public void refreshSession(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        String sessionKey = SESSION_KEY_PREFIX + token;
        String userCodeKey = USER_DATA_KEY_PREFIX + token;
        
        redisTemplate.expire(sessionKey, properties.getSessionTimeout(), TimeUnit.SECONDS);
        redisTemplate.expire(userCodeKey, properties.getSessionTimeout(), TimeUnit.SECONDS);
    }

    @Override
    public void createSession(String token, Map<String, Object> userData) {
        if (token == null || token.isEmpty() || userData == null) {
            return;
        }
        
        String sessionKey = SESSION_KEY_PREFIX + token;
        String userCodeKey = USER_DATA_KEY_PREFIX + token;
        
        redisTemplate.opsForValue().set(sessionKey, "valid", properties.getSessionTimeout(), TimeUnit.SECONDS);
        
        if (userData.containsKey("userCode")) {
            redisTemplate.opsForValue().set(userCodeKey, userData.get("userCode"), 
                properties.getSessionTimeout(), TimeUnit.SECONDS);
        }
        
        String userDataKey = "budget:user:data:" + token;
        redisTemplate.opsForHash().putAll(userDataKey, userData);
        redisTemplate.expire(userDataKey, properties.getSessionTimeout(), TimeUnit.SECONDS);
    }

    @Override
    public void deleteSession(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }
        String sessionKey = SESSION_KEY_PREFIX + token;
        String userCodeKey = USER_DATA_KEY_PREFIX + token;
        String userDataKey = "budget:user:data:" + token;
        
        redisTemplate.delete(sessionKey);
        redisTemplate.delete(userCodeKey);
        redisTemplate.delete(userDataKey);
    }

    @Override
    public Map<String, Object> getSessionData(String token) {
        if (token == null || token.isEmpty()) {
            return new HashMap<>();
        }
        String userDataKey = "budget:user:data:" + token;
        Map<Object, Object> data = redisTemplate.opsForHash().entries(userDataKey);
        Map<String, Object> result = new HashMap<>();
        data.forEach((key, value) -> result.put(key.toString(), value));
        return result;
    }

    @Override
    public Object getSessionAttribute(String token, String key) {
        if (token == null || token.isEmpty() || key == null) {
            return null;
        }
        String userDataKey = "budget:user:data:" + token;
        return redisTemplate.opsForHash().get(userDataKey, key);
    }

    @Override
    public void setSessionAttribute(String token, String key, Object value) {
        if (token == null || token.isEmpty() || key == null) {
            return;
        }
        String userDataKey = "budget:user:data:" + token;
        redisTemplate.opsForHash().put(userDataKey, key, value);
    }

    @Override
    public void removeSessionAttribute(String token, String key) {
        if (token == null || token.isEmpty() || key == null) {
            return;
        }
        String userDataKey = "budget:user:data:" + token;
        redisTemplate.opsForHash().delete(userDataKey, key);
    }
}