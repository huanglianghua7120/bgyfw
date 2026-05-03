package com.budget.security.utils;

import com.budget.security.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

@Component
public class SessionContext {

    @Autowired
    private SessionService sessionService;

    private static ThreadLocal<String> currentToken = new ThreadLocal<>();

    public void setCurrentToken(String token) {
        currentToken.set(token);
    }

    public String getCurrentToken() {
        return currentToken.get();
    }

    public void clear() {
        currentToken.remove();
    }

    public Object getAttribute(String key) {
        String token = getCurrentToken();
        return token != null ? sessionService.getSessionAttribute(token, key) : null;
    }

    public void setAttribute(String key, Object value) {
        String token = getCurrentToken();
        if (token != null) {
            sessionService.setSessionAttribute(token, key, value);
        }
    }

    public void removeAttribute(String key) {
        String token = getCurrentToken();
        if (token != null) {
            sessionService.removeSessionAttribute(token, key);
        }
    }
}