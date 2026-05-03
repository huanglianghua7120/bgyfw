package com.example.budget.mapper.template;

import com.example.budget.entity.template.Template;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface TemplateMapper {

    List<Template> findAll();

    Template findById(Long id);

    Template findByCode(String code);

    boolean existsByCode(String code);

    void insert(Template template);

    void update(Template template);

    void deleteById(Long id);

    void deleteByCode(String code);

    List<Template> findByPage(Map<String, Object> params);

    int count(Map<String, Object> params);
}