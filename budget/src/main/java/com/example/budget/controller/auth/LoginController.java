package com.example.budget.controller.auth;

import com.budget.security.annotation.NoAuth;
import com.budget.security.service.SessionService;
import com.budget.security.utils.TokenUtils;
import com.example.budget.entity.user.User;
import com.example.budget.mapper.user.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@NoAuth
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SessionService sessionService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginData, HttpServletRequest request, HttpServletResponse response) {
        String username = loginData.get("username");
        String password = loginData.get("password");

        logger.info("用户登录 - 用户名: {}", username);

        Map<String, Object> result = new HashMap<>();

        User user = userMapper.findByUsername(username);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return result;
        }

        if (user.getStatus() != 1) {
            result.put("success", false);
            result.put("message", "用户已被禁用");
            return result;
        }

        String token = TokenUtils.generateToken();
        Map<String, Object> userData = new HashMap<>();
        userData.put("userCode", user.getCode());
        userData.put("username", user.getUsername());
        userData.put("name", user.getName());
        userData.put("user", user);
        
        sessionService.createSession(token, userData);

        Cookie tokenCookie = new Cookie("token", token);
        tokenCookie.setMaxAge(2 * 60 * 60);
        tokenCookie.setPath("/");
        tokenCookie.setHttpOnly(true);
        response.addCookie(tokenCookie);

        result.put("success", true);
        result.put("message", "登录成功");
        result.put("token", token);
        result.put("username", user.getUsername());
        result.put("name", user.getName());
        return result;
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request, HttpServletResponse response) {
        String token = extractToken(request);

        if (token != null) {
            sessionService.deleteSession(token);
        }

        Cookie tokenCookie = new Cookie("token", "");
        tokenCookie.setMaxAge(0);
        tokenCookie.setPath("/");
        response.addCookie(tokenCookie);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "登出成功");
        return result;
    }

    @GetMapping("/currentUser")
    public Map<String, Object> getCurrentUser(HttpServletRequest request) {
        String token = extractToken(request);
        Map<String, Object> result = new HashMap<>();

        if (token == null) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }

        User user = (User) sessionService.getSessionAttribute(token, "user");
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在或会话已过期");
            return result;
        }

        result.put("success", true);
        result.put("user", user);
        return result;
    }

    @GetMapping("/checkLogin")
    public Map<String, Object> checkLogin(HttpServletRequest request) {
        String token = extractToken(request);
        Map<String, Object> result = new HashMap<>();

        if (token != null && sessionService.validateSession(token)) {
            User user = (User) sessionService.getSessionAttribute(token, "user");
            result.put("loggedIn", true);
            result.put("username", user != null ? user.getUsername() : "");
            result.put("name", user != null ? user.getName() : "");
        } else {
            result.put("loggedIn", false);
        }
        return result;
    }

    private String extractToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }

        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return request.getParameter("token");
    }

    @RequestMapping("/")
    public String index() {
        return "<html><body><h1>欢迎使用预算系统</h1><p><a href='/login.html'>点击登录</a></p></body></html>";
    }
}
