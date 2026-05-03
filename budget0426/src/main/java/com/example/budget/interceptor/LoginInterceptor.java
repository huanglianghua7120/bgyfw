package com.example.budget.interceptor;

import com.example.budget.annotation.NoAuth;
import com.example.budget.service.RedisSessionService;
import com.example.budget.utils.RequestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisSessionService redisSessionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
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

        if (requestUri.equals("/login.html") || requestUri.equals("/") || requestUri.equals("/index.html")) {
            return true;
        }

        if (requestUri.startsWith("/api/auth/login") || requestUri.equals("/favicon.ico")) {
            return true;
        }

        if (requestUri.startsWith("/css/") || requestUri.startsWith("/js/") || requestUri.startsWith("/images/") || requestUri.startsWith("/fonts/")) {
            return true;
        }

        if (requestUri.startsWith("/pages/")) {
            return true;
        }

        String token = RequestUtils.getTokenFromRequest(request);

        if (token != null && redisSessionService.validateSession(token)) {
            redisSessionService.refreshSession(token);
            return true;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"success\":false,\"message\":\"未登录或登录已过期\"}");
        return false;
    }
}
