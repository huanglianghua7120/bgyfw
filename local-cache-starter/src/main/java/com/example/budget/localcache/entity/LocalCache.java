package com.example.budget.localcache.entity;

import java.util.Date;

public class LocalCache {

    private String cacheKey;

    private String cacheValue;

    private Long expireTime;

    private Date createdAt;

    private Date updatedAt;

    public String getCacheKey() {
        return cacheKey;
    }

    public void setCacheKey(String cacheKey) {
        this.cacheKey = cacheKey;
    }

    public String getCacheValue() {
        return cacheValue;
    }

    public void setCacheValue(String cacheValue) {
        this.cacheValue = cacheValue;
    }

    public Long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Long expireTime) {
        this.expireTime = expireTime;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isExpired() {
        if (expireTime == null || expireTime <= 0) {
            return false;
        }
        return System.currentTimeMillis() > expireTime;
    }
}
