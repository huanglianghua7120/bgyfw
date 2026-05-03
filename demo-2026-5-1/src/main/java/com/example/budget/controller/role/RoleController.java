package com.example.budget.controller.role;

import com.budget.security.service.SessionService;
import com.budget.security.utils.RequestUtils;
import com.example.budget.entity.role.Role;
import com.example.budget.entity.user.User;
import com.example.budget.service.role.RoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/roles")
public class RoleController {

    private static final Logger logger = LoggerFactory.getLogger(RoleController.class);

    @Autowired
    private RoleService roleService;
    
    @Autowired
    private SessionService sessionService;

    @GetMapping("/list")
    public Map<String, Object> list(HttpServletRequest request) {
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

            List<Role> roles = roleService.getAllRoles();
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("roleList", roles);
        } catch (Exception e) {
            logger.error("获取角色列表失败", e);
            result.put("success", false);
            result.put("message", "获取角色列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Role role = roleService.getRoleById(id);
            if (role != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("role", role);
            } else {
                result.put("success", false);
                result.put("message", "角色不存在");
            }
        } catch (Exception e) {
            logger.error("获取角色详情失败", e);
            result.put("success", false);
            result.put("message", "获取角色详情失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Role role) {
        Map<String, Object> result = new HashMap<>();
        try {
            Role createdRole = roleService.createRole(role);
            result.put("success", true);
            result.put("message", "创建成功");
            result.put("role", createdRole);
        } catch (Exception e) {
            logger.error("创建角色失败", e);
            result.put("success", false);
            result.put("message", "创建角色失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Role role) {
        Map<String, Object> result = new HashMap<>();
        try {
            Role updatedRole = roleService.updateRole(role);
            result.put("success", true);
            result.put("message", "更新成功");
            result.put("role", updatedRole);
        } catch (Exception e) {
            logger.error("更新角色失败", e);
            result.put("success", false);
            result.put("message", "更新角色失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            roleService.deleteRole(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            logger.error("删除角色失败", e);
            result.put("success", false);
            result.put("message", "删除角色失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/user/{userCode}")
    public Map<String, Object> getRolesByUser(@PathVariable String userCode) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Role> roles = roleService.getRolesByUserCode(userCode);
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("roleList", roles);
        } catch (Exception e) {
            logger.error("获取用户角色失败", e);
            result.put("success", false);
            result.put("message", "获取用户角色失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/assign/user")
    public Map<String, Object> assignRolesToUser(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String userCode = (String) params.get("userCode");
            @SuppressWarnings("unchecked")
            List<String> roleCodes = (List<String>) params.get("roleCodes");
            roleService.assignRolesToUser(userCode, roleCodes);
            result.put("success", true);
            result.put("message", "分配角色成功");
        } catch (Exception e) {
            logger.error("分配角色失败", e);
            result.put("success", false);
            result.put("message", "分配角色失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/menus/{roleCode}")
    public Map<String, Object> getMenusByRole(@PathVariable String roleCode) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<String> menuCodes = roleService.getMenuCodesByRoleCode(roleCode);
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("menuCodes", menuCodes);
        } catch (Exception e) {
            logger.error("获取角色菜单失败", e);
            result.put("success", false);
            result.put("message", "获取角色菜单失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/assign/menus")
    public Map<String, Object> assignMenusToRole(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String roleCode = (String) params.get("roleCode");
            @SuppressWarnings("unchecked")
            List<String> menuCodes = (List<String>) params.get("menuCodes");
            roleService.assignMenusToRole(roleCode, menuCodes);
            result.put("success", true);
            result.put("message", "分配菜单成功");
        } catch (Exception e) {
            logger.error("分配菜单失败", e);
            result.put("success", false);
            result.put("message", "分配菜单失败: " + e.getMessage());
        }
        return result;
    }
}
