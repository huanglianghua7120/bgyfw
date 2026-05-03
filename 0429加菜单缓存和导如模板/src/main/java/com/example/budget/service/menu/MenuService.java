package com.example.budget.service.menu;

import com.example.budget.entity.menu.Menu;
import com.example.budget.mapper.menu.MenuMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MenuService {

    private static final Logger logger = LoggerFactory.getLogger(MenuService.class);

    @Autowired
    private MenuMapper menuMapper;

    @Autowired
    private MenuCacheService menuCacheService;

    // 获取所有菜单（包含子菜单）- 带缓存
    public List<Menu> getAllMenus() {
        // 优先从缓存获取
        if (menuCacheService.hasAllMenuCache()) {
            logger.debug("从缓存获取所有菜单");
            return menuCacheService.getAllMenuCache();
        }
        
        // 从数据库获取
        logger.debug("从数据库获取所有菜单");
        List<Menu> allMenus = menuMapper.findAll();
        List<Menu> menuTree = buildMenuTree(allMenus);
        
        // 存入缓存
        menuCacheService.setAllMenuCache(menuTree);
        
        return menuTree;
    }

    // 获取所有菜单列表（平面结构）
    public List<Menu> getMenuList() {
        return menuMapper.findAll();
    }

    // 搜索菜单
    public List<Menu> searchMenus(String name, String code) {
        return menuMapper.searchMenus(name, code);
    }

    // 获取所有父菜单
    public List<Menu> getParentMenus() {
        return menuMapper.findParentMenus();
    }

    // 获取菜单详情
    public Menu getMenuById(Long id) {
        return menuMapper.findById(id);
    }

    // 根据编码获取菜单
    public Menu getMenuByCode(String code) {
        return menuMapper.findByCode(code);
    }

    // 创建菜单
    public Menu createMenu(Menu menu) {
        // 检查编码是否已存在
        if (menuMapper.existsByCode(menu.getCode())) {
            throw new RuntimeException("菜单编码已存在");
        }
        // 检查路径是否已存在
        if (menuMapper.existsByPath(menu.getPath())) {
            throw new RuntimeException("菜单路径已存在");
        }
        menuMapper.insert(menu);
        
        // 清空缓存
        menuCacheService.deleteAllMenuCache();
        
        return menu;
    }

    // 更新菜单
    public Menu updateMenu(Menu menu) {
        // 检查编码是否已存在（排除当前菜单）
        if (menuMapper.existsByCodeAndIdNot(menu.getCode(), menu.getId())) {
            throw new RuntimeException("菜单编码已存在");
        }
        // 检查路径是否已存在（排除当前菜单）
        if (menuMapper.existsByPathAndIdNot(menu.getPath(), menu.getId())) {
            throw new RuntimeException("菜单路径已存在");
        }
        menuMapper.update(menu);
        
        // 清空缓存
        menuCacheService.deleteAllMenuCache();
        
        return menu;
    }

    // 删除菜单
    public void deleteMenu(Long id) {
        Menu menu = menuMapper.findById(id);
        if (menu == null) {
            throw new RuntimeException("菜单不存在");
        }
        // 检查是否有子菜单
        List<Menu> subMenus = menuMapper.findByParentCode(menu.getCode());
        if (!subMenus.isEmpty()) {
            throw new RuntimeException("该菜单下有子菜单，无法删除");
        }
        menuMapper.deleteById(id);
        
        // 清空缓存
        menuCacheService.deleteAllMenuCache();
    }

    // 更新菜单状态
    public Menu updateMenuStatus(Long id, Integer status) {
        Menu menu = menuMapper.findById(id);
        if (menu == null) {
            throw new RuntimeException("菜单不存在");
        }
        menu.setStatus(status);
        menuMapper.update(menu);
        
        // 清空缓存
        menuCacheService.deleteAllMenuCache();
        
        return menu;
    }

    // 根据角色编码获取菜单树（带缓存）
    public List<Menu> getMenusByRoleCode(String roleCode) {
        // 优先从缓存获取
        if (menuCacheService.hasMenuCacheByRole(roleCode)) {
            logger.debug("从缓存获取角色菜单: {}", roleCode);
            return menuCacheService.getMenuCacheByRole(roleCode);
        }
        
        // 从数据库获取
        logger.debug("从数据库获取角色菜单: {}", roleCode);
        List<String> menuCodes = getMenuCodesByRoleCode(roleCode);
        List<Menu> menus = getMenusByCodes(menuCodes);
        
        // 存入缓存
        menuCacheService.setMenuCacheByRole(roleCode, menus);
        
        return menus;
    }

    // 获取角色的菜单编码列表
    private List<String> getMenuCodesByRoleCode(String roleCode) {
        return menuMapper.findMenuCodesByRoleCode(roleCode);
    }

    // 构建菜单树
    private List<Menu> buildMenuTree(List<Menu> allMenus) {
        // 先获取所有父菜单
        List<Menu> parentMenus = allMenus.stream()
                .filter(menu -> menu.getParentCode() == null)
                .collect(Collectors.toList());

        // 为每个父菜单添加子菜单
        for (Menu parentMenu : parentMenus) {
            parentMenu.setSubMenus(findSubMenus(allMenus, parentMenu.getCode()));
        }

        return parentMenus;
    }

    // 查找子菜单
    private List<Menu> findSubMenus(List<Menu> allMenus, String parentCode) {
        List<Menu> subMenus = allMenus.stream()
                .filter(menu -> parentCode.equals(menu.getParentCode()))
                .collect(Collectors.toList());

        // 为每个子菜单递归查找子菜单
        for (Menu subMenu : subMenus) {
            subMenu.setSubMenus(findSubMenus(allMenus, subMenu.getCode()));
        }

        return subMenus;
    }

    // 根据菜单代码列表获取菜单树
    public List<Menu> getMenusByCodes(List<String> menuCodes) {
        List<Menu> allMenus = menuMapper.findAll();
        
        List<Menu> filteredMenus = new ArrayList<>();
        for (Menu menu : allMenus) {
            if (menuCodes.contains(menu.getCode())) {
                filteredMenus.add(menu);
            }
        }
        
        List<Menu> resultMenus = new ArrayList<>();
        for (Menu menu : filteredMenus) {
            if (menu.getParentCode() == null) {
                resultMenus.add(menu);
            } else {
                Menu parentMenu = findMenuByCode(filteredMenus, menu.getParentCode());
                if (parentMenu == null) {
                    resultMenus.add(menu);
                }
            }
        }
        
        for (Menu menu : resultMenus) {
            menu.setSubMenus(findSubMenus(filteredMenus, menu.getCode()));
        }
        
        return resultMenus;
    }

    private Menu findMenuByCode(List<Menu> menus, String code) {
        for (Menu menu : menus) {
            if (code.equals(menu.getCode())) {
                return menu;
            }
        }
        return null;
    }

    // 清空所有菜单缓存
    public void clearMenuCache() {
        menuCacheService.deleteAllMenuCache();
    }

    // 清空指定角色的菜单缓存
    public void clearMenuCacheByRole(String roleCode) {
        menuCacheService.deleteMenuCacheByRole(roleCode);
    }
}