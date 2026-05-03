package com.example.budget.service.menu;

import com.example.budget.entity.menu.Menu;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class MenuCacheService {

    private static final Logger logger = LoggerFactory.getLogger(MenuCacheService.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 缓存键前缀
    private static final String MENU_ROLE_KEY_PREFIX = "menu_role_";
    private static final String MENU_ALL_KEY = "menu_all";
    
    // 缓存过期时间（24小时）
    private static final long CACHE_EXPIRE_HOURS = 24;

    /**
     * 获取角色菜单缓存
     */
    @SuppressWarnings("unchecked")
    public List<Menu> getMenuCacheByRole(String roleCode) {
        try {
            String key = MENU_ROLE_KEY_PREFIX + roleCode;
            return (List<Menu>) redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            logger.error("获取角色菜单缓存失败: {}", roleCode, e);
            return null;
        }
    }

    /**
     * 设置角色菜单缓存
     */
    public void setMenuCacheByRole(String roleCode, List<Menu> menus) {
        try {
            String key = MENU_ROLE_KEY_PREFIX + roleCode;
            redisTemplate.opsForValue().set(key, menus, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            logger.debug("设置角色菜单缓存: {}", roleCode);
        } catch (Exception e) {
            logger.error("设置角色菜单缓存失败: {}", roleCode, e);
        }
    }

    /**
     * 获取所有菜单缓存
     */
    @SuppressWarnings("unchecked")
    public List<Menu> getAllMenuCache() {
        try {
            return (List<Menu>) redisTemplate.opsForValue().get(MENU_ALL_KEY);
        } catch (Exception e) {
            logger.error("获取所有菜单缓存失败", e);
            return null;
        }
    }

    /**
     * 设置所有菜单缓存
     */
    public void setAllMenuCache(List<Menu> menus) {
        try {
            redisTemplate.opsForValue().set(MENU_ALL_KEY, menus, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            logger.debug("设置所有菜单缓存");
        } catch (Exception e) {
            logger.error("设置所有菜单缓存失败", e);
        }
    }

    /**
     * 删除指定角色的菜单缓存
     */
    public void deleteMenuCacheByRole(String roleCode) {
        try {
            String key = MENU_ROLE_KEY_PREFIX + roleCode;
            redisTemplate.delete(key);
            logger.debug("删除角色菜单缓存: {}", roleCode);
        } catch (Exception e) {
            logger.error("删除角色菜单缓存失败: {}", roleCode, e);
        }
    }

    /**
     * 删除所有菜单缓存
     */
    public void deleteAllMenuCache() {
        try {
            // 删除所有角色菜单缓存
            Set<String> keys = redisTemplate.keys(MENU_ROLE_KEY_PREFIX + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
            // 删除所有菜单缓存
            redisTemplate.delete(MENU_ALL_KEY);
            logger.debug("删除所有菜单缓存");
        } catch (Exception e) {
            logger.error("删除所有菜单缓存失败", e);
        }
    }

    /**
     * 检查角色菜单缓存是否存在
     */
    public boolean hasMenuCacheByRole(String roleCode) {
        try {
            String key = MENU_ROLE_KEY_PREFIX + roleCode;
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            logger.error("检查角色菜单缓存失败: {}", roleCode, e);
            return false;
        }
    }

    /**
     * 检查所有菜单缓存是否存在
     */
    public boolean hasAllMenuCache() {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(MENU_ALL_KEY));
        } catch (Exception e) {
            logger.error("检查所有菜单缓存失败", e);
            return false;
        }
    }
}