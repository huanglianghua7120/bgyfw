package com.example.budget.service;

import com.example.budget.entity.user.User;
import com.example.budget.utils.TokenUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class RedisSessionService {

    private static final String TOKEN_PREFIX = "session:token:";
    private static final String USER_PREFIX = "session:user:";
    private static final long SESSION_TIMEOUT = 2 * 60 * 60;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public String createSession(User user) {
        String token = TokenUtils.generateToken();

        try {
            String userJson = objectMapper.writeValueAsString(user);
            redisTemplate.opsForValue().set(TOKEN_PREFIX + token, user.getCode(), SESSION_TIMEOUT, TimeUnit.SECONDS);
            redisTemplate.opsForValue().set(USER_PREFIX + user.getCode(), token, SESSION_TIMEOUT, TimeUnit.SECONDS);
            redisTemplate.opsForValue().set(USER_PREFIX + user.getCode() + ":data", userJson, SESSION_TIMEOUT, TimeUnit.SECONDS);
            return token;
        } catch (Exception e) {
            throw new RuntimeException("创建会话失败", e);
        }
    }

    public User getUserByToken(String token) {
        if (!TokenUtils.validateToken(token)) {
            return null;
        }

        try {
            String userCode = redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
            if (userCode == null) {
                return null;
            }

            String userJson = redisTemplate.opsForValue().get(USER_PREFIX + userCode + ":data");
            if (userJson == null) {
                return null;
            }

            return objectMapper.readValue(userJson, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    public String getTokenByUserCode(String userCode) {
        return redisTemplate.opsForValue().get(USER_PREFIX + userCode);
    }

    public boolean validateSession(String token) {
        if (!TokenUtils.validateToken(token)) {
            return false;
        }

        String userCode = redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
        return userCode != null;
    }

    public void destroySession(String token) {
        if (!TokenUtils.validateToken(token)) {
            return;
        }

        try {
            String userCode = redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
            if (userCode != null) {
                redisTemplate.delete(TOKEN_PREFIX + token);
                redisTemplate.delete(USER_PREFIX + userCode);
                redisTemplate.delete(USER_PREFIX + userCode + ":data");
            }
        } catch (Exception e) {
        }
    }

    public void refreshSession(String token) {
        if (!TokenUtils.validateToken(token)) {
            return;
        }

        try {
            String userCode = redisTemplate.opsForValue().get(TOKEN_PREFIX + token);
            if (userCode != null) {
                redisTemplate.expire(TOKEN_PREFIX + token, SESSION_TIMEOUT, TimeUnit.SECONDS);
                redisTemplate.expire(USER_PREFIX + userCode, SESSION_TIMEOUT, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
        }
    }

    public void saveUserData(String userCode, User user) {
        try {
            String userJson = objectMapper.writeValueAsString(user);
            redisTemplate.opsForValue().set(USER_PREFIX + userCode + ":data", userJson, SESSION_TIMEOUT, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new RuntimeException("保存用户数据失败", e);
        }
    }
}
