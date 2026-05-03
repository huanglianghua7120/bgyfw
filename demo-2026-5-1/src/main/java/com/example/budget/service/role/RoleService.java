package com.example.budget.service.role;

import com.example.budget.entity.role.Role;
import com.example.budget.mapper.role.RoleMapper;
import com.example.budget.service.menu.MenuCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private MenuCacheService menuCacheService;

    public List<Role> getAllRoles() {
        return roleMapper.findAll();
    }

    public Role getRoleById(Long id) {
        return roleMapper.findById(id);
    }

    public Role getRoleByCode(String code) {
        return roleMapper.findByCode(code);
    }

    @Transactional
    public Role createRole(Role role) {
        roleMapper.insert(role);
        return role;
    }

    @Transactional
    public Role updateRole(Role role) {
        Role existingRole = getRoleById(role.getId());
        if (existingRole == null) {
            throw new RuntimeException("角色不存在");
        }
        roleMapper.update(role);
        return role;
    }

    @Transactional
    public void deleteRole(Long id) {
        Role role = getRoleById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        if ("ROLE_ADMIN".equals(role.getCode())) {
            throw new RuntimeException("管理员角色不能删除");
        }
        // 删除角色前清空对应的菜单缓存
        menuCacheService.deleteMenuCacheByRole(role.getCode());
        roleMapper.deleteById(id);
    }

    public List<Role> getRolesByUserCode(String userCode) {
        return roleMapper.findRolesByUserCode(userCode);
    }

    @Transactional
    public void assignRolesToUser(String userCode, List<String> roleCodes) {
        roleMapper.deleteUserRoles(userCode);
        if (roleCodes != null && !roleCodes.isEmpty()) {
            roleMapper.assignRolesToUser(userCode, roleCodes);
        }
    }

    public List<String> getMenuCodesByRoleCode(String roleCode) {
        return roleMapper.findMenuCodesByRoleCode(roleCode);
    }

    @Transactional
    public void assignMenusToRole(String roleCode, List<String> menuCodes) {
        roleMapper.deleteRoleMenus(roleCode);
        if (menuCodes != null && !menuCodes.isEmpty()) {
            roleMapper.assignMenusToRole(roleCode, menuCodes);
        }
        // 角色权限变更，清空该角色的菜单缓存
        menuCacheService.deleteMenuCacheByRole(roleCode);
    }

    public boolean hasPermission(String userCode, String menuCode) {
        if ("admin".equals(userCode)) {
            return true;
        }
        List<Role> roles = getRolesByUserCode(userCode);
        for (Role role : roles) {
            List<String> menuCodes = getMenuCodesByRoleCode(role.getCode());
            if (menuCodes.contains(menuCode)) {
                return true;
            }
        }
        return false;
    }
}