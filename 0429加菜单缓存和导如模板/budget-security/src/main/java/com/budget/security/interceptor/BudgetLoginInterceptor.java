package com.budget.security.interceptor;

import com.budget.security.annotation.NoAuth;
import com.budget.security.config.BudgetSecurityProperties;
import com.budget.security.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class BudgetLoginInterceptor implements HandlerInterceptor {

    private SessionService sessionService;

    private BudgetSecurityProperties properties;

    @Autowired
    public void setSessionService(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Autowired
    public void setProperties(BudgetSecurityProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!properties.isEnabled()) {
            return true;
        }

        String requestUri = request.getRequestURI();

        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            NoAuth noAuth = handlerMethod.getMethod().getAnnotation(NoAuth.class);
            if (noAuth == null) {
                noAuth = handlerMethod.getBeanType().getAnnotation(NoAuth.class);
            }
            if (noAuth != null) {
                return true;
            }
        }

        for (String excludePath : properties.getExcludePaths()) {
            if (requestUri.equals(excludePath) || requestUri.startsWith(excludePath)) {
                return true;
            }
        }

        String token = getTokenFromRequest(request);

        if (token != null && sessionService.validateSession(token)) {
            sessionService.refreshSession(token);
            return true;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"success\":false,\"message\":\"未登录或登录已过期\"}");
        return false;
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader(properties.getTokenHeader());
        if (authHeader != null && authHeader.startsWith(properties.getTokenPrefix())) {
            return authHeader.substring(properties.getTokenPrefix().length());
        }
        return null;
    }
}