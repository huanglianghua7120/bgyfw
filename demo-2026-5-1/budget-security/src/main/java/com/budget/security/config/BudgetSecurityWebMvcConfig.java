package com.budget.security.config;

import com.budget.security.interceptor.BudgetLoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@ConditionalOnProperty(prefix = "budget.security", name = "enabled", havingValue = "true", matchIfMissing = true)
public class BudgetSecurityWebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private BudgetLoginInterceptor budgetLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(budgetLoginInterceptor)
                .addPathPatterns("/**");
    }
}