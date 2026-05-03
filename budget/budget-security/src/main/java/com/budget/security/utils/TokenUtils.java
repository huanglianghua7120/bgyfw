package com.budget.security.utils;

import java.util.UUID;

public class TokenUtils {

    public static String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static boolean validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        return token.length() == 32;
    }
}