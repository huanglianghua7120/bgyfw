package com.example.budget.controller.menu;

import com.budget.security.service.SessionService;
import com.budget.security.utils.RequestUtils;
import com.example.budget.entity.menu.Menu;
import com.example.budget.entity.user.User;
import com.example.budget.service.menu.MenuService;
import com.example.budget.service.role.RoleService;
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
@RequestMapping("/menus")
public class MenuController {

    private static final Logger logger = LoggerFactory.getLogger(MenuController.class);

    @Autowired
    private MenuService menuService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private SessionService sessionService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String name, @RequestParam(required = false) String code) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Menu> menus;
            if ((name != null && !name.isEmpty()) || (code != null && !code.isEmpty())) {
                menus = menuService.searchMenus(name != null ? name : "", code != null ? code : "");
            } else {
                menus = menuService.getMenuList();
            }
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("menuList", menus);
            result.put("total", menus.size());
        } catch (Exception e) {
            logger.error("获取菜单列表失败", e);
            result.put("success", false);
            result.put("message", "获取菜单列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/tree")
    public Map<String, Object> tree() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Menu> menus = menuService.getAllMenus();
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("menuTree", menus);
        } catch (Exception e) {
            logger.error("获取菜单树失败", e);
            result.put("success", false);
            result.put("message", "获取菜单树失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/tree/byuser")
    public Map<String, Object> treeByUser(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String token = RequestUtils.getTokenFromRequest(request);
            User currentUser = (User) sessionService.getSessionAttribute(token, "user");

            if (currentUser == null) {
                result.put("success", false);
                result.put("message", "未登录");
                return result;
            }

            List<Menu> menus;
            if ("admin".equals(currentUser.getUsername())) {
                menus = menuService.getAllMenus();
            } else {
                menus = new ArrayList<>();
                List<com.example.budget.entity.role.Role> roles = roleService.getRolesByUserCode(currentUser.getCode());
                for (com.example.budget.entity.role.Role role : roles) {
                    // 使用带缓存的方法获取角色菜单
                    List<Menu> roleMenus = menuService.getMenusByRoleCode(role.getCode());
                    // 合并菜单（去重）
                    for (Menu menu : roleMenus) {
                        if (!menus.stream().anyMatch(m -> m.getCode().equals(menu.getCode()))) {
                            menus.add(menu);
                        }
                    }
                }
            }

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("menuTree", menus);
        } catch (Exception e) {
            logger.error("获取用户菜单失败", e);
            result.put("success", false);
            result.put("message", "获取用户菜单失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/parent")
    public Map<String, Object> getParentMenus() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Menu> menus = menuService.getParentMenus();
            result.put("success", true);
            result.put("message", "查询成功");
            result.put("parentMenus", menus);
        } catch (Exception e) {
            logger.error("获取父菜单失败", e);
            result.put("success", false);
            result.put("message", "获取父菜单失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Menu menu = menuService.getMenuById(id);
            if (menu != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("menu", menu);
            } else {
                result.put("success", false);
                result.put("message", "菜单不存在");
            }
        } catch (Exception e) {
            logger.error("获取菜单详情失败", e);
            result.put("success", false);
            result.put("message", "获取菜单详情失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Menu menu) {
        Map<String, Object> result = new HashMap<>();
        try {
            Menu createdMenu = menuService.createMenu(menu);
            result.put("success", true);
            result.put("message", "创建成功");
            result.put("menu", createdMenu);
        } catch (Exception e) {
            logger.error("创建菜单失败", e);
            result.put("success", false);
            result.put("message", "创建菜单失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Menu menu) {
        Map<String, Object> result = new HashMap<>();
        try {
            Menu updatedMenu = menuService.updateMenu(menu);
            result.put("success", true);
            result.put("message", "更新成功");
            result.put("menu", updatedMenu);
        } catch (Exception e) {
            logger.error("更新菜单失败", e);
            result.put("success", false);
            result.put("message", "更新菜单失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            menuService.deleteMenu(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            logger.error("删除菜单失败", e);
            result.put("success", false);
            result.put("message", "删除菜单失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/updateStatus/{id}")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        try {
            Menu updatedMenu = menuService.updateMenuStatus(id, status);
            result.put("success", true);
            result.put("message", "更新状态成功");
            result.put("menu", updatedMenu);
        } catch (Exception e) {
            logger.error("更新菜单状态失败", e);
            result.put("success", false);
            result.put("message", "更新菜单状态失败: " + e.getMessage());
        }
        return result;
    }
}