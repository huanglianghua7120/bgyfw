package com.example.budget.service.budget;

import com.example.budget.entity.budget.BudgetItem;
import com.example.budget.entity.budget.BudgetTemplateRel;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface BudgetService {

    /**
     * 获取预算列表（分页）
     */
    List<BudgetItem> getBudgetItemsByPage(Map<String, Object> params);

    /**
     * 获取预算总数
     */
    int getBudgetCount(Map<String, Object> params);

    /**
     * 根据ID获取预算
     */
    BudgetItem getBudgetById(Long id);

    /**
     * 根据编码获取预算
     */
    BudgetItem getBudgetByCode(String code);

    /**
     * 创建预算
     */
    BudgetItem createBudget(BudgetItem budgetItem);

    /**
     * 更新预算
     */
    BudgetItem updateBudget(BudgetItem budgetItem);

    /**
     * 删除预算
     */
    void deleteBudget(Long id);

    /**
     * 更新预算状态
     */
    BudgetItem updateBudgetStatus(Long id, Integer status);

    /**
     * 关联模板（功能与模板关联）
     */
    void associateTemplate(String functionCode, String functionName, String templateCode);

    /**
     * 获取功能关联的模板信息
     */
    BudgetTemplateRel getAssociatedTemplate(String functionCode);

    /**
     * 导出预算数据到Excel（基于模板）
     */
    void exportToExcel(Long budgetId, HttpServletResponse response);

    /**
     * 批量导出预算数据到Excel（基于模板和查询条件）
     */
    void exportAllToExcel(Map<String, Object> params, HttpServletResponse response);
}
