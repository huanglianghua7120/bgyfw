package com.example.budget.service.template;

import com.example.budget.entity.template.Template;
import com.example.budget.mapper.template.TemplateMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TemplateServiceImpl implements TemplateService {

    @Autowired
    private TemplateMapper templateMapper;

    private static final String TEMPLATE_DIR = "C:\\temp\\templates\\";

    @Override
    public List<Template> getAllTemplates() {
        return templateMapper.findAll();
    }

    @Override
    public List<Template> getTemplatesByPage(Map<String, Object> params) {
        int pageNum = params.get("pageNum") != null ? (Integer) params.get("pageNum") : 1;
        int pageSize = params.get("pageSize") != null ? (Integer) params.get("pageSize") : 10;
        params.put("offset", (pageNum - 1) * pageSize);
        params.put("size", pageSize);
        return templateMapper.findByPage(params);
    }

    @Override
    public int getTemplateCount(Map<String, Object> params) {
        return templateMapper.count(params);
    }

    @Override
    public Template getTemplateById(Long id) {
        return templateMapper.findById(id);
    }

    @Override
    public Template getTemplateByCode(String code) {
        return templateMapper.findByCode(code);
    }

    @Override
    @Transactional
    public Template createTemplate(String code, String name, String description, MultipartFile file) {
        if (templateMapper.existsByCode(code)) {
            throw new RuntimeException("模板编码已存在");
        }

        String filePath = saveFile(file);

        Template template = new Template();
        template.setCode(code);
        template.setName(name);
        template.setDescription(description);
        template.setFilePath(filePath);
        template.setFileName(file.getOriginalFilename());
        template.setFileSize(file.getSize());

        templateMapper.insert(template);
        return template;
    }

    @Override
    @Transactional
    public Template updateTemplate(Long id, String name, String description, MultipartFile file) {
        Template existingTemplate = getTemplateById(id);
        if (existingTemplate == null) {
            throw new RuntimeException("模板不存在");
        }

        String filePath = existingTemplate.getFilePath();
        String fileName = existingTemplate.getFileName();
        Long fileSize = existingTemplate.getFileSize();

        if (file != null && !file.isEmpty()) {
            // 删除旧文件
            deleteFile(existingTemplate.getFilePath());
            // 保存新文件
            filePath = saveFile(file);
            fileName = file.getOriginalFilename();
            fileSize = file.getSize();
        }

        existingTemplate.setName(name);
        existingTemplate.setDescription(description);
        existingTemplate.setFilePath(filePath);
        existingTemplate.setFileName(fileName);
        existingTemplate.setFileSize(fileSize);

        templateMapper.update(existingTemplate);
        return existingTemplate;
    }

    @Override
    @Transactional
    public void deleteTemplate(Long id) {
        Template template = getTemplateById(id);
        if (template == null) {
            throw new RuntimeException("模板不存在");
        }

        // 删除文件
        deleteFile(template.getFilePath());

        // 删除数据库记录
        templateMapper.deleteById(id);
    }

    private String saveFile(MultipartFile file) {
        // 验证文件格式
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isValidExcelFormat(originalFilename)) {
            throw new RuntimeException("不支持的文件格式，仅支持 .xls、.xlsx、.xlsm 格式");
        }

        // 确保目录存在
        File dir = new File(TEMPLATE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成唯一文件名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFilename = UUID.randomUUID().toString() + extension;
        String filePath = TEMPLATE_DIR + newFilename;

        try {
            file.transferTo(new File(filePath));
        } catch (IOException e) {
            throw new RuntimeException("文件保存失败: " + e.getMessage(), e);
        }

        return filePath;
    }

    private boolean isValidExcelFormat(String filename) {
        String lowerFilename = filename.toLowerCase();
        return lowerFilename.endsWith(".xls") || lowerFilename.endsWith(".xlsx") || lowerFilename.endsWith(".xlsm");
    }

    private void deleteFile(String filePath) {
        if (filePath != null && !filePath.isEmpty()) {
            File file = new File(filePath);
            if (file.exists()) {
                file.delete();
            }
        }
    }
}