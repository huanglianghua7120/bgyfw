package com.example.budget.mapper.budget;

import com.example.budget.entity.budget.BudgetTemplateRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BudgetTemplateRelMapper {

    BudgetTemplateRel findById(@Param("id") Long id);

    BudgetTemplateRel findByFunctionCode(@Param("functionCode") String functionCode);

    List<BudgetTemplateRel> findByTemplateCode(@Param("templateCode") String templateCode);

    List<BudgetTemplateRel> findAll();

    boolean existsByFunctionCode(@Param("functionCode") String functionCode);

    int insert(BudgetTemplateRel rel);

    int update(BudgetTemplateRel rel);

    int updateByFunctionCode(@Param("functionCode") String functionCode, @Param("functionName") String functionName, @Param("templateCode") String templateCode);

    int deleteById(@Param("id") Long id);

    int deleteByFunctionCode(@Param("functionCode") String functionCode);

    int deleteByTemplateCode(@Param("templateCode") String templateCode);
}
