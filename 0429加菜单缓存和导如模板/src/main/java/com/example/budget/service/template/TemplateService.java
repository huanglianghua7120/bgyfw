package com.example.budget.service.template;

import com.example.budget.entity.template.Template;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface TemplateService {

    /**
     * 获取所有模板列表
     * @return 模板列表
     */
    List<Template> getAllTemplates();

    /**
     * 分页查询模板
     * @param params 查询参数（name, pageNum, pageSize）
     * @return 模板列表
     */
    List<Template> getTemplatesByPage(Map<String, Object> params);

    /**
     * 获取模板总数
     * @param params 查询参数（name）
     * @return 模板总数
     */
    int getTemplateCount(Map<String, Object> params);

    /**
     * 根据ID获取模板
     * @param id 模板ID
     * @return 模板信息
     */
    Template getTemplateById(Long id);

    /**
     * 根据编码获取模板
     * @param code 模板编码
     * @return 模板信息
     */
    Template getTemplateByCode(String code);

    /**
     * 创建模板（上传文件）
     * @param code 模板编码
     * @param name 模板名称
     * @param description 模板描述
     * @param file 上传的文件
     * @return 创建的模板
     */
    Template createTemplate(String code, String name, String description, MultipartFile file);

    /**
     * 更新模板
     * @param id 模板ID
     * @param name 模板名称
     * @param description 模板描述
     * @param file 上传的文件（可选）
     * @return 更新后的模板
     */
    Template updateTemplate(Long id, String name, String description, MultipartFile file);

    /**
     * 删除模板
     * @param id 模板ID
     */
    void deleteTemplate(Long id);
}