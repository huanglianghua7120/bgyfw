package com.example.budget.controller.user;

import com.example.budget.utils.PasswordUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class PasswordController {

    @GetMapping("/encodePassword")
    public Map<String, Object> encodePassword(@RequestParam String password) {
        String encodedPassword = PasswordUtils.encodePassword(password);
        Map<String, Object> response = new HashMap<>();
        response.put("password", password);
        response.put("encodedPassword", encodedPassword);
        return response;
    }
}