package com.example.budget.mapper.menu;

import com.example.budget.entity.menu.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MenuMapper {

    Menu findById(@Param("id") Long id);

    Menu findByCode(@Param("code") String code);

    List<Menu> findAll();

    List<Menu> findParentMenus();

    List<Menu> findMenusByCodes(@Param("codes") List<String> codes);

    List<Menu> searchMenus(@Param("name") String name, @Param("code") String code);

    List<Menu> findByParentCode(@Param("parentCode") String parentCode);

    List<String> findMenuCodesByRoleCode(@Param("roleCode") String roleCode);

    boolean existsByCode(@Param("code") String code);

    boolean existsByPath(@Param("path") String path);

    boolean existsByCodeAndIdNot(@Param("code") String code, @Param("id") Long id);

    boolean existsByPathAndIdNot(@Param("path") String path, @Param("id") Long id);

    int insert(Menu menu);

    int update(Menu menu);

    int deleteById(@Param("id") Long id);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
