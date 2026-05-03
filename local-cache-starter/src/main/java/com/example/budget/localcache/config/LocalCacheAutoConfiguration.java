package com.example.budget.localcache.config;

import com.example.budget.localcache.mapper.LocalCacheMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
@ConditionalOnProperty(name = "local.cache.enabled", havingValue = "true", matchIfMissing = false)
public class LocalCacheAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(LocalCacheMapper.class)
    public LocalCacheMapper localCacheMapper() {
        throw new RuntimeException("LocalCacheMapper not found. Please ensure MyBatis is configured and local_cache table exists.");
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean(name = "redisTemplate")
    public RedisTemplate<String, Object> redisTemplate(@Autowired(required = false) RedisConnectionFactory connectionFactory,
                                                        LocalCacheMapper localCacheMapper,
                                                        ObjectMapper objectMapper) {
        LocalCacheRedisTemplate template = new LocalCacheRedisTemplate(localCacheMapper, objectMapper);
        return template;
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean(name = "stringRedisTemplate")
    public RedisTemplate<String, String> stringRedisTemplate(@Autowired(required = false) RedisConnectionFactory connectionFactory,
                                                              LocalCacheMapper localCacheMapper,
                                                              ObjectMapper objectMapper) {
        LocalCacheStringRedisTemplate template = new LocalCacheStringRedisTemplate(localCacheMapper, objectMapper);
        return template;
    }

    public static class LocalCacheStringRedisTemplate extends RedisTemplate<String, String> {
        private final LocalCacheMapper localCacheMapper;
        private final ObjectMapper objectMapper;

        public LocalCacheStringRedisTemplate(LocalCacheMapper localCacheMapper, ObjectMapper objectMapper) {
            this.localCacheMapper = localCacheMapper;
            this.objectMapper = objectMapper;
        }

        @Override
        public void afterPropertiesSet() {
            // 空实现，避免检查 RedisConnectionFactory
        }
    }
}
