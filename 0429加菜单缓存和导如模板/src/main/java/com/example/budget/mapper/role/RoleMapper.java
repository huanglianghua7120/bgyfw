package com.example.budget.mapper.role;

import com.example.budget.entity.role.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoleMapper {

    Role findById(@Param("id") Long id);

    Role findByCode(@Param("code") String code);

    List<Role> findAll();

    List<Role> findRolesByUserCode(@Param("userCode") String userCode);

    List<String> findMenuCodesByRoleCode(@Param("roleCode") String roleCode);

    int insert(Role role);

    int update(Role role);

    int deleteById(@Param("id") Long id);

    int assignRolesToUser(@Param("userCode") String userCode, @Param("roleCodes") List<String> roleCodes);

    int deleteUserRoles(@Param("userCode") String userCode);

    int assignMenusToRole(@Param("roleCode") String roleCode, @Param("menuCodes") List<String> menuCodes);

    int deleteRoleMenus(@Param("roleCode") String roleCode);
}
