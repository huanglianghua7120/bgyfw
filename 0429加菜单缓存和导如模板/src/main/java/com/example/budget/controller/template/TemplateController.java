package com.example.budget.controller.template;

import com.budget.security.service.SessionService;
import com.example.budget.entity.template.Template;
import com.example.budget.entity.user.User;
import com.example.budget.service.template.TemplateService;
import com.budget.security.utils.RequestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/templates")
public class TemplateController {

    private static final Logger logger = LoggerFactory.getLogger(TemplateController.class);

    @Autowired
    private TemplateService templateService;
    
    @Autowired
    private SessionService sessionService;

    @GetMapping("/list")
    public Map<String, Object> list(HttpServletRequest request,
                                    @RequestParam(required = false) String name,
                                    @RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            String token = RequestUtils.getTokenFromRequest(request);
            if (token == null || !sessionService.validateSession(token)) {
                result.put("success", false);
                result.put("message", "用户未登录");
                return result;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("name", name);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);

            List<Template> templates = templateService.getTemplatesByPage(params);
            int total = templateService.getTemplateCount(params);

            List<Map<String, Object>> templateList = new ArrayList<>();
            for (Template template : templates) {
                Map<String, Object> templateMap = new HashMap<>();
                templateMap.put("id", template.getId());
                templateMap.put("code", template.getCode());
                templateMap.put("name", template.getName());
                templateMap.put("description", template.getDescription());
                templateMap.put("fileName", template.getFileName());
                templateMap.put("fileSize", formatFileSize(template.getFileSize()));
                templateMap.put("createdAt", template.getCreatedAt());
                templateList.add(templateMap);
            }

            result.put("success", true);
            result.put("message", "查询成功");
            result.put("templateList", templateList);
            result.put("total", total);
            result.put("pageNum", pageNum);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int) Math.ceil((double) total / pageSize));
        } catch (Exception e) {
            logger.error("获取模板列表失败", e);
            result.put("success", false);
            result.put("message", "获取模板列表失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Template template = templateService.getTemplateById(id);
            if (template != null) {
                result.put("success", true);
                result.put("message", "查询成功");
                result.put("template", template);
            } else {
                result.put("success", false);
                result.put("message", "模板不存在");
            }
        } catch (Exception e) {
            logger.error("获取模板详情失败", e);
            result.put("success", false);
            result.put("message", "获取模板详情失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestParam String code,
                                      @RequestParam String name,
                                      @RequestParam(required = false) String description,
                                      @RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            if (file == null || file.isEmpty()) {
                result.put("success", false);
                result.put("message", "请选择要上传的文件");
                return result;
            }

            Template template = templateService.createTemplate(code, name, description, file);
            result.put("success", true);
            result.put("message", "创建成功");
            result.put("template", template);
        } catch (Exception e) {
            logger.error("创建模板失败", e);
            result.put("success", false);
            result.put("message", "创建模板失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestParam Long id,
                                      @RequestParam String name,
                                      @RequestParam(required = false) String description,
                                      @RequestParam(value = "file", required = false) MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            Template template = templateService.updateTemplate(id, name, description, file);
            result.put("success", true);
            result.put("message", "更新成功");
            result.put("template", template);
        } catch (Exception e) {
            logger.error("更新模板失败", e);
            result.put("success", false);
            result.put("message", "更新模板失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            templateService.deleteTemplate(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            logger.error("删除模板失败", e);
            result.put("success", false);
            result.put("message", "删除模板失败: " + e.getMessage());
        }
        return result;
    }

    @GetMapping("/export/{id}")
    public void export(@PathVariable Long id, HttpServletResponse response) {
        try {
            Template template = templateService.getTemplateById(id);
            if (template == null) {
                response.getWriter().write("模板不存在");
                return;
            }

            File file = new File(template.getFilePath());
            if (!file.exists()) {
                response.getWriter().write("文件不存在");
                return;
            }

            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + 
                URLEncoder.encode(template.getFileName(), "UTF-8"));

            try (FileInputStream fis = new FileInputStream(file);
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int len;
                while ((len = fis.read(buffer)) != -1) {
                    os.write(buffer, 0, len);
                }
            }
        } catch (IOException e) {
            logger.error("导出模板失败", e);
        }
    }

    private String formatFileSize(Long fileSize) {
        if (fileSize == null || fileSize <= 0) {
            return "0 B";
        }
        String[] units = {"B", "KB", "MB", "GB"};
        int unitIndex = 0;
        double size = fileSize;
        while (size >= 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }
        return String.format("%.2f %s", size, units[unitIndex]);
    }
}