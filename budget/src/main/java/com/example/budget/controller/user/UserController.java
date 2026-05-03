package com.example.budget.controller.user;

import com.budget.security.service.SessionService;
import com.example.budget.entity.user.User;
import com.example.budget.mapper.user.UserMapper;
import com.example.budget.utils.PasswordUtils;
import com.budget.security.utils.RequestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private SessionService sessionService;

    @GetMapping("/list")
    public Map<String, Object> list(HttpServletRequest request, @RequestParam(required = false) String name, @RequestParam(required = false) String code) {
        Map<String, Object> result = new HashMap<>();
        try {
            String token = RequestUtils.getTokenFromRequest(request);
            if (token == null || !sessionService.validateSession(token)) {
                result.put("success", false);
                result.put("message", "用户未登录");
                return result;
            }
            
            Map<String, Object> userData = sessionService.getSessionData(token);
            User currentUser = (User) userData.get("user");
            if (currentUser == null) {
                result.put("success", false);
                result.put("message", "用户未登录");
                return result;
            }

            logger.info("获取用户列表 - 当前登录用户: {}", currentUser.getUsername());

            List<User> users = userMapper.findAll();
            if ((name != null && !name.isEmpty()) || (code != null && !code.isEmpty())) {
                List<User> filteredUsers = new ArrayList<>();
                for (User user : users) {
                    boolean nameMatch = name == null || name.isEmpty() || user.getName().contains(name);
                    boolean codeMatch = code == null || code.isEmpty() || user.getCode().contains(code);
                    if (nameMatch && codeMatch) {
                        filteredUsers.add(user);
                    }
                }
                users = filteredUsers;
            }

            List<Map<String, Object>> userList = new ArrayList<>();
            for (User user : users) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("code", user.getCode());
                userMap.put("username", user.getUsername());
                userMap.put("name", user.getName());
                userMap.put("email", user.getEmail());
                userMap.put("phone", user.getPhone());
                userMap.put("status", user.getStatus());
                userList.add(userMap);
            }

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("userList", userList);
            result.put("total", users.size());

            return result;
        } catch (Exception e) {
            logger.error("获取用户列表失败", e);
            result.put("success", false);
            result.put("message", "获取用户列表失败: " + e.getMessage());
            return result;
        }
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userMapper.findById(id);
            if (user != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("user", user);
            } else {
                result.put("success", false);
                result.put("message", "用户不存在");
            }
        } catch (Exception e) {
            logger.error("获取用户详情失败", e);
            result.put("success", false);
            result.put("message", "获取用户详情失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (userMapper.existsByCode(user.getCode())) {
                throw new RuntimeException("用户编码已存在");
            }
            if (userMapper.existsByUsername(user.getUsername())) {
                throw new RuntimeException("用户名已存在");
            }
            if (user.getEmail() != null && userMapper.existsByEmail(user.getEmail())) {
                throw new RuntimeException("邮箱已存在");
            }
            user.setPassword(PasswordUtils.encodePassword(user.getPassword()));
            if (user.getStatus() == null) {
                user.setStatus(1);
            }
            userMapper.insert(user);
            result.put("success", true);
            result.put("message", "创建成功");
            result.put("user", user);
        } catch (Exception e) {
            logger.error("创建用户失败", e);
            result.put("success", false);
            result.put("message", "创建用户失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        try {
            User existingUser = userMapper.findById(user.getId());
            if (existingUser == null) {
                throw new RuntimeException("用户不存在");
            }
            if (!existingUser.getCode().equals(user.getCode()) && userMapper.existsByCode(user.getCode())) {
                throw new RuntimeException("用户编码已存在");
            }
            if (!existingUser.getUsername().equals(user.getUsername()) && userMapper.existsByUsername(user.getUsername())) {
                throw new RuntimeException("用户名已存在");
            }
            if (user.getEmail() != null && !user.getEmail().equals(existingUser.getEmail()) && userMapper.existsByEmail(user.getEmail())) {
                throw new RuntimeException("邮箱已存在");
            }
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                user.setPassword(PasswordUtils.encodePassword(user.getPassword()));
            } else {
                user.setPassword(existingUser.getPassword());
            }
            userMapper.update(user);
            result.put("success", true);
            result.put("message", "更新成功");
            result.put("user", user);
        } catch (Exception e) {
            logger.error("更新用户失败", e);
            result.put("success", false);
            result.put("message", "更新用户失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            userMapper.deleteById(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            logger.error("删除用户失败", e);
            result.put("success", false);
            result.put("message", "删除用户失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/updateStatus/{id}")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        try {
            User user = userMapper.findById(id);
            if (user == null) {
                throw new RuntimeException("用户不存在");
            }
            user.setStatus(status);
            userMapper.update(user);
            result.put("success", true);
            result.put("message", "更新状态成功");
            result.put("user", user);
        } catch (Exception e) {
            logger.error("更新用户状态失败", e);
            result.put("success", false);
            result.put("message", "更新用户状态失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/currentUser")
    public Map<String, Object> getCurrentUser(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();

        try {
            String token = RequestUtils.getTokenFromRequest(request);
            if (token == null || !sessionService.validateSession(token)) {
                result.put("success", false);
                result.put("message", "用户未登录");
                return result;
            }
            
            Map<String, Object> userData = sessionService.getSessionData(token);
            User currentUser = (User) userData.get("user");
            if (currentUser == null) {
                result.put("success", false);
                result.put("message", "用户未登录");
                return result;
            }

            result.put("success", true);
            result.put("id", currentUser.getId());
            result.put("code", currentUser.getCode());
            result.put("username", currentUser.getUsername());
            result.put("name", currentUser.getName());
            result.put("email", currentUser.getEmail());
            result.put("phone", currentUser.getPhone());
            result.put("status", currentUser.getStatus());

            return result;
        } catch (Exception e) {
            logger.error("获取当前用户失败", e);
            result.put("success", false);
            result.put("message", "获取当前用户失败: " + e.getMessage());
            return result;
        }
    }

    @GetMapping("/roles/{userCode}")
    public Map<String, Object> getUserRoles(@PathVariable String userCode) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<String> roleCodes = userMapper.getRoleCodesByUserCode(userCode);
            result.put("success", true);
            result.put("roleCodes", roleCodes);
        } catch (Exception e) {
            logger.error("获取用户角色失败", e);
            result.put("success", false);
            result.put("message", "获取用户角色失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/assign/roles")
    public Map<String, Object> assignRoles(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String userCode = (String) params.get("userCode");
            List<String> roleCodes = (List<String>) params.get("roleCodes");
            
            // 先删除用户的所有角色
            userMapper.deleteUserRoles(userCode);
            
            // 如果有角色，则分配
            if (roleCodes != null && !roleCodes.isEmpty()) {
                userMapper.assignRoles(userCode, roleCodes);
            }
            
            result.put("success", true);
            result.put("message", "角色分配成功");
        } catch (Exception e) {
            logger.error("角色分配失败", e);
            result.put("success", false);
            result.put("message", "角色分配失败: " + e.getMessage());
        }
        return result;
    }
}