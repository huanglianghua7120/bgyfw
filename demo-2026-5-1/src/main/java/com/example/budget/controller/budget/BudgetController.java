package com.example.budget.controller.budget;

import com.example.budget.entity.budget.BudgetItem;
import com.example.budget.entity.budget.BudgetTemplateRel;
import com.example.budget.entity.template.Template;
import com.example.budget.mapper.template.TemplateMapper;
import com.example.budget.service.budget.BudgetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/budget")
public class BudgetController {

    private static final Logger logger = LoggerFactory.getLogger(BudgetController.class);

    @Autowired
    private BudgetService budgetService;

    @Autowired
    private TemplateMapper templateMapper;

    private static final String FUNCTION_CODE = "BUDGET_CREATE";
    private static final String FUNCTION_NAME = "预算编制";

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String deptCode,
            @RequestParam(required = false) String budgetYear,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            params.put("deptCode", deptCode);
            params.put("budgetYear", budgetYear);
            params.put("status", status);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);

            List<BudgetItem> budgets = budgetService.getBudgetItemsByPage(params);
            int total = budgetService.getBudgetCount(params);

            List<Map<String, Object>> budgetList = new ArrayList<>();
            for (BudgetItem budget : budgets) {
                Map<String, Object> budgetMap = new HashMap<>();
                budgetMap.put("id", budget.getId());
                budgetMap.put("code", budget.getCode());
                budgetMap.put("name", budget.getName());
                budgetMap.put("deptCode", budget.getDeptCode());
                budgetMap.put("deptName", budget.getDeptName());
                budgetMap.put("budgetYear", budget.getBudgetYear());
                budgetMap.put("budgetMonth", budget.getBudgetMonth());
                budgetMap.put("itemCategory", budget.getItemCategory());
                budgetMap.put("amount", budget.getAmount());
                budgetMap.put("currency", budget.getCurrency());
                budgetMap.put("description", budget.getDescription());
                budgetMap.put("status", budget.getStatus());
                budgetMap.put("statusText", getStatusText(budget.getStatus()));
                budgetMap.put("createdAt", budget.getCreatedAt());
                budgetMap.put("updatedAt", budget.getUpdatedAt());
                budgetList.add(budgetMap);
            }

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", budgetList);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int) Math.ceil((double) total / pageSize));

        } catch (Exception e) {
            logger.error("获取预算列表失败", e);
            result.put("success", false);
            result.put("message", "获取预算列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            BudgetItem budget = budgetService.getBudgetById(id);
            if (budget != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", budget);
            } else {
                result.put("success", false);
                result.put("message", "预算不存在");
            }
        } catch (Exception e) {
            logger.error("获取预算详情失败", e);
            result.put("success", false);
            result.put("message", "获取预算详情失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody BudgetItem budgetItem) {
        Map<String, Object> result = new HashMap<>();
        try {
            BudgetItem created = budgetService.createBudget(budgetItem);
            result.put("success", true);
            result.put("message", "创建成功");
            result.put("data", created);
        } catch (Exception e) {
            logger.error("创建预算失败", e);
            result.put("success", false);
            result.put("message", "创建预算失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody BudgetItem budgetItem) {
        Map<String, Object> result = new HashMap<>();
        try {
            BudgetItem updated = budgetService.updateBudget(budgetItem);
            result.put("success", true);
            result.put("message", "更新成功");
            result.put("data", updated);
        } catch (Exception e) {
            logger.error("更新预算失败", e);
            result.put("success", false);
            result.put("message", "更新预算失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            budgetService.deleteBudget(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            logger.error("删除预算失败", e);
            result.put("success", false);
            result.put("message", "删除预算失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/updateStatus/{id}")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        Map<String, Object> result = new HashMap<>();
        try {
            BudgetItem updated = budgetService.updateBudgetStatus(id, status);
            result.put("success", true);
            result.put("message", "更新状态成功");
            result.put("data", updated);
        } catch (Exception e) {
            logger.error("更新预算状态失败", e);
            result.put("success", false);
            result.put("message", "更新预算状态失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/templates")
    public Map<String, Object> getTemplates() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Template> templates = templateMapper.findAll();
            List<Map<String, Object>> templateList = new ArrayList<>();
            for (Template template : templates) {
                Map<String, Object> templateMap = new HashMap<>();
                templateMap.put("code", template.getCode());
                templateMap.put("name", template.getName());
                templateMap.put("fileName", template.getFileName());
                templateList.add(templateMap);
            }

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("data", templateList);
        } catch (Exception e) {
            logger.error("获取模板列表失败", e);
            result.put("success", false);
            result.put("message", "获取模板列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/currentTemplate")
    public Map<String, Object> getCurrentTemplate() {
        Map<String, Object> result = new HashMap<>();
        try {
            BudgetTemplateRel rel = budgetService.getAssociatedTemplate(FUNCTION_CODE);
            if (rel != null) {
                Template template = templateMapper.findByCode(rel.getTemplateCode());
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("data", rel);
                result.put("templateName", template != null ? template.getName() : "");
            } else {
                result.put("success", true);
                result.put("message", "未关联模板");
                result.put("data", null);
            }
        } catch (Exception e) {
            logger.error("获取关联模板失败", e);
            result.put("success", false);
            result.put("message", "获取关联模板失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/associateTemplate")
    public Map<String, Object> associateTemplate(@RequestParam String templateCode) {
        Map<String, Object> result = new HashMap<>();
        try {
            budgetService.associateTemplate(FUNCTION_CODE, FUNCTION_NAME, templateCode);
            result.put("success", true);
            result.put("message", "关联模板成功");
        } catch (Exception e) {
            logger.error("关联模板失败", e);
            result.put("success", false);
            result.put("message", "关联模板失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/export/{budgetId}")
    public void export(@PathVariable Long budgetId, HttpServletResponse response) {
        try {
            budgetService.exportToExcel(budgetId, response);
        } catch (Exception e) {
            logger.error("导出预算失败", e);
            try {
                response.getWriter().write("{\"success\": false, \"message\": \"导出失败: " + e.getMessage() + "\"}");
            } catch (IOException ioException) {
                logger.error("写入响应失败", ioException);
            }
        }
    }

    @GetMapping("/exportAll")
    public void exportAll(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String deptCode,
            @RequestParam(required = false) String budgetYear,
            @RequestParam(required = false) Integer status,
            HttpServletResponse response) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            params.put("deptCode", deptCode);
            params.put("budgetYear", budgetYear);
            params.put("status", status);
            
            budgetService.exportAllToExcel(params, response);
        } catch (Exception e) {
            logger.error("批量导出预算失败", e);
            try {
                response.getWriter().write("{\"success\": false, \"message\": \"批量导出失败: " + e.getMessage() + "\"}");
            } catch (IOException ioException) {
                logger.error("写入响应失败", ioException);
            }
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 1:
                return "草稿";
            case 2:
                return "提交审核";
            case 3:
                return "审核通过";
            case 4:
                return "审核驳回";
            default:
                return "未知";
        }
    }
}
