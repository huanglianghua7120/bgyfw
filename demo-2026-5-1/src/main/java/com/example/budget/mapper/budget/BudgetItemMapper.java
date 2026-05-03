package com.example.budget.mapper.budget;

import com.example.budget.entity.budget.BudgetItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface BudgetItemMapper {

    BudgetItem findById(@Param("id") Long id);

    BudgetItem findByIdWithTemplate(@Param("id") Long id);

    BudgetItem findByCode(@Param("code") String code);

    List<BudgetItem> findAll();

    List<BudgetItem> findByPage(Map<String, Object> params);

    int count(Map<String, Object> params);

    List<BudgetItem> search(Map<String, Object> params);

    List<BudgetItem> findAllByParams(Map<String, Object> params);

    boolean existsByCode(@Param("code") String code);

    boolean existsByCodeAndIdNot(@Param("code") String code, @Param("id") Long id);

    int insert(BudgetItem budgetItem);

    int update(BudgetItem budgetItem);

    int deleteById(@Param("id") Long id);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}