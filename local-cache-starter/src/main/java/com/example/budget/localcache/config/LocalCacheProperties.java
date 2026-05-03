package com.example.budget.localcache.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "local.cache")
public class LocalCacheProperties {
    private boolean enabled = false;
    private String tableName = "local_cache";
    private boolean enableExpireCleanup = true;
    private long expireCleanupIntervalSeconds = 3600;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public boolean isEnableExpireCleanup() {
        return enableExpireCleanup;
    }

    public void setEnableExpireCleanup(boolean enableExpireCleanup) {
        this.enableExpireCleanup = enableExpireCleanup;
    }

    public long getExpireCleanupIntervalSeconds() {
        return expireCleanupIntervalSeconds;
    }

    public void setExpireCleanupIntervalSeconds(long expireCleanupIntervalSeconds) {
        this.expireCleanupIntervalSeconds = expireCleanupIntervalSeconds;
    }
}
