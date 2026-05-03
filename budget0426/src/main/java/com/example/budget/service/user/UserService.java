package com.example.budget.service.user;

import com.example.budget.entity.user.User;
import java.util.List;
import java.util.Map;

public interface UserService {

    /**
     * 获取用户列表
     * @param params 查询参数
     * @return 用户列表
     */
    List<User> getUserList(Map<String, Object> params);

    /**
     * 根据ID获取用户
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserById(Long id);

    /**
     * 根据编码获取用户
     * @param code 用户编码
     * @return 用户信息
     */
    User getUserByCode(String code);

    /**
     * 根据用户名获取用户
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);

    /**
     * 创建用户
     * @param user 用户信息
     * @return 创建结果
     */
    User createUser(User user);

    /**
     * 更新用户
     * @param user 用户信息
     * @return 更新结果
     */
    User updateUser(User user);

    /**
     * 删除用户
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 启用/禁用用户
     * @param id 用户ID
     * @param status 状态（1:启用, 0:禁用）
     */
    void updateUserStatus(Long id, Integer status);
}