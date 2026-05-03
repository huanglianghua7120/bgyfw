package com.budget.security.config;

import com.budget.security.interceptor.BudgetLoginInterceptor;
import com.budget.security.service.SessionService;
import com.budget.security.service.impl.RedisSessionServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
@EnableConfigurationProperties(BudgetSecurityProperties.class)
public class BudgetSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(SessionService.class)
    public SessionService sessionService() {
        return new RedisSessionServiceImpl();
    }

    @Bean
    @ConditionalOnMissingBean(BudgetLoginInterceptor.class)
    public BudgetLoginInterceptor budgetLoginInterceptor(SessionService sessionService, BudgetSecurityProperties properties) {
        BudgetLoginInterceptor interceptor = new BudgetLoginInterceptor();
        interceptor.setSessionService(sessionService);
        interceptor.setProperties(properties);
        return interceptor;
    }
}