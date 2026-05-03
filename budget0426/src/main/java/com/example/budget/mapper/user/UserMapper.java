package com.example.budget.mapper.user;

import com.example.budget.entity.user.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User findById(@Param("id") Long id);

    User findByUsername(@Param("username") String username);

    User findByCode(@Param("code") String code);

    List<User> findAll();

    int insert(User user);

    int update(User user);

    int deleteById(@Param("id") Long id);

    boolean existsByCode(@Param("code") String code);

    boolean existsByUsername(@Param("username") String username);

    boolean existsByEmail(@Param("email") String email);

    // 分配角色给用户
    void assignRoles(@Param("userCode") String userCode, @Param("roleCodes") List<String> roleCodes);

    // 根据用户编码获取角色编码列表
    List<String> getRoleCodesByUserCode(@Param("userCode") String userCode);

    // 删除用户的所有角色
    void deleteUserRoles(@Param("userCode") String userCode);
}
