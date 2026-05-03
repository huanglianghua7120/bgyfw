package com.budget.security.service;

import java.util.Map;

public interface SessionService {

    boolean validateSession(String token);

    void refreshSession(String token);

    void createSession(String token, Map<String, Object> userData);

    void deleteSession(String token);

    Map<String, Object> getSessionData(String token);

    Object getSessionAttribute(String token, String key);

    void setSessionAttribute(String token, String key, Object value);

    void removeSessionAttribute(String token, String key);
}