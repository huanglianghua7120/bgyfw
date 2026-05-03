package com.example.budget.localcache.config;

import com.example.budget.localcache.entity.LocalCache;
import com.example.budget.localcache.mapper.LocalCacheMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.*;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class LocalCacheRedisTemplate extends RedisTemplate<String, Object> {

    private final LocalCacheMapper localCacheMapper;
    private final ObjectMapper objectMapper;
    private boolean enableLocalCache = true;

    public LocalCacheRedisTemplate(LocalCacheMapper localCacheMapper, ObjectMapper objectMapper) {
        this.localCacheMapper = localCacheMapper;
        this.objectMapper = objectMapper;
        setKeySerializer(new StringRedisSerializer());
        setValueSerializer(new StringRedisSerializer());
        setHashKeySerializer(new StringRedisSerializer());
        setHashValueSerializer(new StringRedisSerializer());
    }

    public void setEnableLocalCache(boolean enableLocalCache) {
        this.enableLocalCache = enableLocalCache;
    }

    public boolean isEnableLocalCache() {
        return enableLocalCache;
    }

    @Override
    public ValueOperations<String, Object> opsForValue() {
        return new LocalCacheValueOperations(this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public BoundValueOperations<String, Object> boundValueOps(String key) {
        return new LocalCacheBoundValueOperations(key, this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public ListOperations<String, Object> opsForList() {
        return new LocalCacheListOperations(this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public BoundListOperations<String, Object> boundListOps(String key) {
        return new LocalCacheBoundListOperations(key, this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public SetOperations<String, Object> opsForSet() {
        return new LocalCacheSetOperations(this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public BoundSetOperations<String, Object> boundSetOps(String key) {
        return new LocalCacheBoundSetOperations(key, this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public ZSetOperations<String, Object> opsForZSet() {
        return new LocalCacheZSetOperations(this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public BoundZSetOperations<String, Object> boundZSetOps(String key) {
        return new LocalCacheBoundZSetOperations(key, this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public HashOperations<String, Object, Object> opsForHash() {
        return new LocalCacheHashOperations(this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public BoundHashOperations<String, Object, Object> boundHashOps(String key) {
        return new LocalCacheBoundHashOperations(key, this.localCacheMapper, this.objectMapper, this.enableLocalCache);
    }

    @Override
    public Boolean hasKey(String key) {
        if (!enableLocalCache) return false;
        LocalCache cache = localCacheMapper.findByKey(key);
        if (cache == null) return false;
        if (cache.isExpired()) {
            localCacheMapper.deleteByKey(key);
            return false;
        }
        return true;
    }

    @Override
    public Boolean delete(String key) {
        if (!enableLocalCache) return false;
        return localCacheMapper.deleteByKey(key) > 0;
    }

    @Override
    public Long delete(Collection<String> keys) {
        if (!enableLocalCache || keys == null || keys.isEmpty()) return 0L;
        return (long) localCacheMapper.deleteByKeys(new ArrayList<>(keys));
    }

    @Override
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        if (!enableLocalCache) return false;
        LocalCache cache = localCacheMapper.findByKey(key);
        if (cache == null) return false;
        long expireTime = System.currentTimeMillis() + unit.toMillis(timeout);
        return localCacheMapper.updateExpireTime(key, expireTime) > 0;
    }

    @Override
    public Boolean expireAt(String key, Date date) {
        if (!enableLocalCache || date == null) return false;
        LocalCache cache = localCacheMapper.findByKey(key);
        if (cache == null) return false;
        return localCacheMapper.updateExpireTime(key, date.getTime()) > 0;
    }

    @Override
    public Object get(String key) {
        if (!enableLocalCache) return null;
        LocalCache cache = localCacheMapper.findByKey(key);
        if (cache == null) return null;
        if (cache.isExpired()) {
            localCacheMapper.deleteByKey(key);
            return null;
        }
        return cache.getCacheValue();
    }

    public void put(String key, Object value) {
        if (!enableLocalCache) return;
        LocalCache cache = new LocalCache();
        cache.setCacheKey(key);
        cache.setCacheValue(value != null ? value.toString() : null);
        localCacheMapper.save(cache);
    }

    @Override
    public Boolean setBit(String key, long offset, boolean value) {
        return false;
    }

    @Override
    public Boolean getBit(String key, long offset) {
        return false;
    }

    @Override
    public Long bitCount(String key) {
        return 0L;
    }

    @Override
    public Set<String> keys(String pattern) {
        if (!enableLocalCache) return Collections.emptySet();
        List<LocalCache> allCache = localCacheMapper.findAll();
        String regex = patternToRegex(pattern);
        return allCache.stream()
                .map(LocalCache::getCacheKey)
                .filter(k -> !k.isEmpty())
                .filter(k -> k.matches(regex))
                .collect(Collectors.toSet());
    }

    private String patternToRegex(String pattern) {
        StringBuilder sb = new StringBuilder("^");
        for (char c : pattern.toCharArray()) {
            if (c == '*') sb.append(".*");
            else if (c == '?') sb.append(".");
            else if (c == '.') sb.append("\\.");
            else sb.append(c);
        }
        sb.append("$");
        return sb.toString();
    }

    @Override
    public Long getExpire(String key) {
        if (!enableLocalCache) return -1L;
        LocalCache cache = localCacheMapper.findByKey(key);
        if (cache == null || cache.getExpireTime() == null || cache.getExpireTime() <= 0) return -1L;
        long remaining = cache.getExpireTime() - System.currentTimeMillis();
        return remaining > 0 ? remaining : -2L;
    }

    @Override
    public Long getDatabaseSize() {
        if (!enableLocalCache) return 0L;
        return localCacheMapper.count();
    }

    @Override
    public String getName() {
        return "LocalCacheRedisTemplate";
    }

    @Override
    public Boolean isOpen() {
        return true;
    }

    @Override
    public void afterPropertiesSet() {}

    @Override
    public void destroy() {}

    @Override
    public Boolean rename(String oldKey, String newKey) {
        if (!enableLocalCache) return false;
        LocalCache cache = localCacheMapper.findByKey(oldKey);
        if (cache == null) return false;
        localCacheMapper.deleteByKey(oldKey);
        cache.setCacheKey(newKey);
        localCacheMapper.save(cache);
        return true;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<Object> parseList(String str) {
        if (str == null || str.isEmpty()) return new ArrayList<>();
        if (str.startsWith("[") && str.endsWith("]")) {
            try {
                return objectMapper.readValue(str, List.class);
            } catch (Exception e) {
            }
        }
        List<Object> list = new ArrayList<>();
        list.add(str);
        return list;
    }

    private String serializeList(List<Object> list) {
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return list.toString();
        }
    }

    private class LocalCacheValueOperations implements ValueOperations<String, Object> {
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheValueOperations(LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public void set(String key, Object value) {
            if (!enabled) return;
            LocalCache cache = new LocalCache();
            cache.setCacheKey(key);
            cache.setCacheValue(value != null ? value.toString() : null);
            mapper.save(cache);
        }

        @Override
        public void set(String key, Object value, long timeout, TimeUnit unit) {
            if (!enabled) return;
            LocalCache cache = new LocalCache();
            cache.setCacheKey(key);
            cache.setCacheValue(value != null ? value.toString() : null);
            cache.setExpireTime(System.currentTimeMillis() + unit.toMillis(timeout));
            mapper.save(cache);
        }

        @Override
        public Boolean setIfAbsent(String key, Object value) {
            if (!enabled) return false;
            LocalCache existing = mapper.findByKey(key);
            if (existing == null || existing.isExpired()) {
                set(key, value);
                return true;
            }
            return false;
        }

        @Override
        public Boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
            if (!enabled) return false;
            LocalCache existing = mapper.findByKey(key);
            if (existing == null || existing.isExpired()) {
                set(key, value, timeout, unit);
                return true;
            }
            return false;
        }

        @Override
        public Boolean setIfPresent(String key, Object value) {
            if (!enabled) return false;
            LocalCache existing = mapper.findByKey(key);
            if (existing != null && !existing.isExpired()) {
                set(key, value);
                return true;
            }
            return false;
        }

        @Override
        public Object get(Object key) {
            if (!enabled) return null;
            LocalCache cache = mapper.findByKey(key.toString());
            if (cache == null) return null;
            if (cache.isExpired()) {
                mapper.deleteByKey(key.toString());
                return null;
            }
            return cache.getCacheValue();
        }

        @Override
        public Object getAndSet(String key, Object value) {
            if (!enabled) return null;
            Object oldValue = get(key);
            set(key, value);
            return oldValue;
        }

        @Override
        public String getString(String key) {
            Object value = get(key);
            return value != null ? value.toString() : null;
        }

        @Override
        public Long increment(String key) {
            return increment(key, 1);
        }

        @Override
        public Long increment(String key, long delta) {
            if (!enabled) return null;
            LocalCache cache = mapper.findByKey(key);
            long newValue = 0;
            if (cache != null && !cache.isExpired()) {
                try {
                    newValue = Long.parseLong(cache.getCacheValue()) + delta;
                } catch (NumberFormatException e) {
                    newValue = delta;
                }
            } else {
                newValue = delta;
            }
            set(key, String.valueOf(newValue));
            return newValue;
        }

        @Override
        public Double increment(String key, double delta) {
            if (!enabled) return null;
            LocalCache cache = mapper.findByKey(key);
            double newValue = 0;
            if (cache != null && !cache.isExpired()) {
                try {
                    newValue = Double.parseDouble(cache.getCacheValue()) + delta;
                } catch (NumberFormatException e) {
                    newValue = delta;
                }
            } else {
                newValue = delta;
            }
            set(key, String.valueOf(newValue));
            return newValue;
        }

        @Override
        public Long decrement(String key) {
            return increment(key, -1);
        }

        @Override
        public Long decrement(String key, long delta) {
            return increment(key, -delta);
        }

        @Override
        public Long size(String key) {
            if (!enabled) return 0L;
            LocalCache cache = mapper.findByKey(key);
            if (cache == null) return 0L;
            return (long) (cache.getCacheValue() != null ? cache.getCacheValue().length() : 0);
        }

        @Override
        public Long leftPush(String key, Object value) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            list.add(0, value);
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Long rightPush(String key, Object value) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            list.add(value);
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Object leftPop(String key) {
            if (!enabled) return null;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            if (list.isEmpty()) return null;
            Object result = list.remove(0);
            set(key, serializeList(list));
            return result;
        }

        @Override
        public Object rightPop(String key) {
            if (!enabled) return null;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            if (list.isEmpty()) return null;
            Object result = list.remove(list.size() - 1);
            set(key, serializeList(list));
            return result;
        }

        @Override
        public Set<Object> members(String key) {
            if (!enabled) return Collections.emptySet();
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            return new LinkedHashSet<>(list);
        }

        @Override
        public Boolean isMember(String key, Object o) {
            if (!enabled) return false;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            return list.contains(o);
        }

        @Override
        public Set<Object> intersect(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> intersect(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> union(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> union(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> difference(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> difference(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Object randomMember(String key) {
            if (!enabled) return null;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            if (list.isEmpty()) return null;
            Random random = new Random();
            return list.get(random.nextInt(list.size()));
        }

        @Override
        public Set<Object> distinctRandomMembers(String key, long count) {
            return Collections.emptySet();
        }

        @Override
        public List<Object> randomMembers(String key, long count) {
            return Collections.emptyList();
        }

        @Override
        public Long add(String key, Object... values) {
            return 0L;
        }

        @Override
        public Long remove(String key, long count, Object value) {
            return 0L;
        }

        @Override
        public Long remove(String key, Object... values) {
            return 0L;
        }

        @Override
        public Long move(String key, int i, String k1) {
            return 0L;
        }

        @Override
        public Boolean randomMember() {
            return false;
        }

        @Override
        public Double incrementScore(String key, Object o, double v) {
            return null;
        }

        @Override
        public Double score(String key, Object o) {
            return null;
        }

        @Override
        public Long rank(String key, Object o) {
            return null;
        }

        @Override
        public Long reverseRank(String key, Object o) {
            return null;
        }

        @Override
        public void multi(Set<String> set) {}

        @Override
        public void discard() {}

        @Override
        public List<Object> exec() {
            return Collections.emptyList();
        }

        @Override
        public Set<Object> getOperations() {
            return Collections.emptySet();
        }

        @Override
        public Long size() {
            return 0L;
        }

        @Override
        public Object getAndSetString(String key, String value) {
            return null;
        }

        @Override
        public String getAndSetString(String key, String value, long l, TimeUnit timeUnit) {
            return null;
        }

        @Override
        public Object getAndSet(String key, Object value, long l, TimeUnit timeUnit) {
            return null;
        }

        @Override
        public String getString(String key, long start, long end) {
            return null;
        }

        @Override
        public String getString(String key, long start, long end, String s) {
            return null;
        }

        @Override
        public Long setBit(String key, long offset, boolean value) {
            return 0L;
        }

        @Override
        public Boolean getBit(String key, long offset) {
            return false;
        }

        @Override
        public Long bitCount(String key, long start, long end) {
            return 0L;
        }

        @Override
        public Long bitCount(String key) {
            return 0L;
        }

        @Override
        public Object getRange(String key, long start, long end) {
            if (!enabled) return null;
            Object value = get(key);
            if (value == null) return null;
            String str = value.toString();
            if (start < 0) start = str.length() + start;
            if (end < 0) end = str.length() + end;
            if (start >= str.length()) return "";
            end = Math.min(end, str.length() - 1);
            return str.substring((int) start, (int) end + 1);
        }

        @Override
        public void setRange(String key, Object value, long start) {
            if (!enabled) return;
            Object existing = get(key);
            String str = existing != null ? existing.toString() : "";
            String val = value != null ? value.toString() : "";
            String result;
            if (start >= str.length()) {
                result = str + val;
            } else {
                result = str.substring(0, (int) start) + val + str.substring((int) start + val.length());
            }
            set(key, result);
        }

        @Override
        public Boolean append(String key, String value) {
            if (!enabled) return false;
            Object existing = get(key);
            String str = existing != null ? existing.toString() : "";
            set(key, str + value);
            return true;
        }

        @Override
        public String substring(String key, long start, long end) {
            Object value = getRange(key, start, end);
            return value != null ? value.toString() : null;
        }

        @Override
        public Long strlen(String key) {
            if (!enabled) return 0L;
            Object value = get(key);
            return value != null ? (long) value.toString().length() : 0L;
        }

        @Override
        public Long leftPush(String key, Object pivot, Object value) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            int idx = list.indexOf(pivot);
            if (idx >= 0) {
                list.add(idx, value);
            } else {
                list.add(value);
            }
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Long leftPushAll(String key, Object... values) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            for (Object v : values) {
                list.add(0, v);
            }
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Long leftPushAll(String key, Collection<Object> values) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            List<Object> reversed = new ArrayList<>(values);
            Collections.reverse(reversed);
            for (Object v : reversed) {
                list.add(0, v);
            }
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Long leftPushIfPresent(String key, Object value) {
            if (!enabled) return 0L;
            Object existing = get(key);
            if (existing == null) return 0L;
            return leftPush(key, value);
        }

        @Override
        public Long rightPush(String key, Object pivot, Object value) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            int idx = list.indexOf(pivot);
            if (idx >= 0) {
                list.add(idx + 1, value);
            } else {
                list.add(value);
            }
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Long rightPushAll(String key, Object... values) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            for (Object v : values) {
                list.add(v);
            }
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Long rightPushAll(String key, Collection<Object> values) {
            if (!enabled) return 0L;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            list.addAll(values);
            set(key, serializeList(list));
            return (long) list.size();
        }

        @Override
        public Long rightPushIfPresent(String key, Object value) {
            if (!enabled) return 0L;
            Object existing = get(key);
            if (existing == null) return 0L;
            return rightPush(key, value);
        }

        @Override
        public Object leftPop(String key, long timeout, TimeUnit unit) {
            return leftPop(key);
        }

        @Override
        public Object rightPop(String key, long timeout, TimeUnit unit) {
            return rightPop(key);
        }

        @Override
        public Object rpoplpush(String srcKey, String dstKey) {
            if (!enabled) return null;
            Object value = rightPop(srcKey);
            if (value != null) {
                leftPush(dstKey, value);
            }
            return value;
        }

        @Override
        public Object rpoplpush(String srcKey, String dstKey, long timeout, TimeUnit unit) {
            return rpoplpush(srcKey, dstKey);
        }

        @Override
        public Long leftSize(String key) {
            return size(key);
        }

        @Override
        public Long index(String key, long index) {
            if (!enabled) return null;
            Object existing = get(key);
            List<Object> list = existing != null ? parseList(existing.toString()) : new ArrayList<>();
            int idx = (int) index;
            if (idx < 0) idx = list.size() + idx;
            if (idx < 0 || idx >= list.size()) return null;
            return (long) list.get(idx).toString().length();
        }

        @Override
        public Object pop(String key) {
            return rightPop(key);
        }

        @Override
        public Object pop(String key, long timeout, TimeUnit unit) {
            return pop(key);
        }
    }

    private class LocalCacheBoundValueOperations implements BoundValueOperations<String, Object> {
        private final String key;
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheBoundValueOperations(String key, LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.key = key;
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public void set(Object value) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            ops.set(key, value);
        }

        @Override
        public void set(Object value, long timeout, TimeUnit unit) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            ops.set(key, value, timeout, unit);
        }

        @Override
        public Boolean setIfAbsent(Object value) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.setIfAbsent(key, value);
        }

        @Override
        public Object get() {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.get(key);
        }

        @Override
        public Object getAndSet(Object value) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.getAndSet(key, value);
        }

        @Override
        public Long increment() {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.increment(key);
        }

        @Override
        public Long decrement() {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.decrement(key);
        }

        @Override
        public Long size() {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.size(key);
        }

        @Override
        public RedisOperations<String, Object> getOperations() {
            return LocalCacheRedisTemplate.this;
        }

        @Override
        public Boolean setIfAbsent(Object value, long timeout, TimeUnit unit) {
            return false;
        }

        @Override
        public Boolean setIfPresent(Object value) {
            return false;
        }

        @Override
        public Boolean setIfPresent(Object value, long timeout, TimeUnit unit) {
            return false;
        }

        @Override
        public String getString() {
            return null;
        }

        @Override
        public String getAndSetString(String value) {
            return null;
        }

        @Override
        public Long increment(long delta) {
            return null;
        }

        @Override
        public Double increment(double delta) {
            return null;
        }

        @Override
        public Long decrement(long delta) {
            return null;
        }

        @Override
        public Boolean setBit(long offset, boolean value) {
            return false;
        }

        @Override
        public Boolean getBit(long offset) {
            return false;
        }

        @Override
        public Long bitCount() {
            return 0L;
        }

        @Override
        public Object getRange(long start, long end) {
            return null;
        }

        @Override
        public void setRange(Object value, long start) {}

        @Override
        public Boolean append(String value) {
            return false;
        }

        @Override
        public String substring(long start, long end) {
            return null;
        }

        @Override
        public Long strlen() {
            return 0L;
        }

        @Override
        public Object getAndSet(Object value, long timeout, TimeUnit unit) {
            return null;
        }
    }

    private class LocalCacheListOperations implements ListOperations<String, Object> {
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheListOperations(LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public Long leftPush(String key, Object value) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.leftPush(key, value);
        }

        @Override
        public Long rightPush(String key, Object value) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.rightPush(key, value);
        }

        @Override
        public Object leftPop(String key) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.leftPop(key);
        }

        @Override
        public Object rightPop(String key) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.rightPop(key);
        }

        @Override
        public Long size(String key) {
            LocalCacheValueOperations ops = new LocalCacheValueOperations(mapper, objMapper, enabled);
            return ops.size(key);
        }

        @Override
        public Long remove(String key, long count, Object value) {
            return 0L;
        }

        @Override
        public Object index(String key, long index) {
            return null;
        }

        @Override
        public void set(String key, Object value, long index) {}

        @Override
        public void trim(String key, long start, long end) {}

        @Override
        public Long leftPush(String key, Object pivot, Object value) {
            return 0L;
        }

        @Override
        public Long leftPushAll(String key, Object... values) {
            return 0L;
        }

        @Override
        public Long leftPushAll(String key, Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long leftPushIfPresent(String key, Object value) {
            return 0L;
        }

        @Override
        public Long rightPush(String key, Object pivot, Object value) {
            return 0L;
        }

        @Override
        public Long rightPushAll(String key, Object... values) {
            return 0L;
        }

        @Override
        public Long rightPushAll(String key, Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long rightPushIfPresent(String key, Object value) {
            return 0L;
        }

        @Override
        public Object leftPop(String key, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object rightPop(String key, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object rpoplpush(String srcKey, String dstKey) {
            return null;
        }

        @Override
        public Object rpoplpush(String srcKey, String dstKey, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Long leftSize(String key) {
            return 0L;
        }

        @Override
        public List<Object> range(String key, long start, long end) {
            return Collections.emptyList();
        }

        @Override
        public void set(String key, Object value, long index, Long longValue, TimeUnit timeUnit) {}

        @Override
        public Object leftPopAndRightPush(String sourceKey, String destinationKey) {
            return null;
        }

        @Override
        public Object leftPopAndRightPush(String sourceKey, String destinationKey, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object rightPopAndLeftPush(String sourceKey, String destinationKey) {
            return null;
        }

        @Override
        public Object rightPopAndLeftPush(String sourceKey, String destinationKey, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object lastLeftPush(String key, String value) {
            return null;
        }

        @Override
        public Long lastRightPush(String key, String value) {
            return 0L;
        }

        @Override
        public Object lastLeftPop(String key) {
            return null;
        }

        @Override
        public Object lastRightPop(String key) {
            return null;
        }

        @Override
        public Object lastRightPoplpush(String srcKey, String dstKey) {
            return null;
        }

        @Override
        public Object lastRightPoplpush(String srcKey, String dstKey, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object lastLeftPop(String key, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object lastRightPop(String key, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Long keepStyled(long key, boolean b) {
            return 0L;
        }

        @Override
        public Long keepStyled(String key, long start, long end, boolean keepTtl) {
            return 0L;
        }

        @Override
        public Long rightPushOrigin(String key, Object value, long timeout, TimeUnit unit, boolean b) {
            return 0L;
        }

        @Override
        public Long rightPushDestination(String key, Object value, long timeout, TimeUnit unit, boolean b) {
            return 0L;
        }

        @Override
        public RedisOperations<String, Object> getOperations() {
            return LocalCacheRedisTemplate.this;
        }

        @Override
        public Long lastLeftPush(String key, Object value) {
            return 0L;
        }

        @Override
        public Long lastRightPush(String key, Object value) {
            return 0L;
        }

        @Override
        public Long rightPushAll(long key, Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long leftPushAll(long key, Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long rightPushIfPresent(long key, Object value) {
            return 0L;
        }

        @Override
        public Long leftPushIfPresent(long key, Object value) {
            return 0L;
        }

        @Override
        public Object index(String key, long index, ValueIndexFrom valueIndexFrom) {
            return null;
        }
    }

    private class LocalCacheBoundListOperations implements BoundListOperations<String, Object> {
        private final String key;
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheBoundListOperations(String key, LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.key = key;
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public Long leftPush(Object value) {
            LocalCacheListOperations ops = new LocalCacheListOperations(mapper, objMapper, enabled);
            return ops.leftPush(key, value);
        }

        @Override
        public Long rightPush(Object value) {
            LocalCacheListOperations ops = new LocalCacheListOperations(mapper, objMapper, enabled);
            return ops.rightPush(key, value);
        }

        @Override
        public Object leftPop() {
            LocalCacheListOperations ops = new LocalCacheListOperations(mapper, objMapper, enabled);
            return ops.leftPop(key);
        }

        @Override
        public Object rightPop() {
            LocalCacheListOperations ops = new LocalCacheListOperations(mapper, objMapper, enabled);
            return ops.rightPop(key);
        }

        @Override
        public Long size() {
            LocalCacheListOperations ops = new LocalCacheListOperations(mapper, objMapper, enabled);
            return ops.size(key);
        }

        @Override
        public RedisOperations<String, Object> getOperations() {
            return LocalCacheRedisTemplate.this;
        }

        @Override
        public Long leftPush(Object value, long timeout, TimeUnit unit) {
            return 0L;
        }

        @Override
        public Long leftPush(Object pivot, Object value) {
            return 0L;
        }

        @Override
        public Long leftPushAll(Object... values) {
            return 0L;
        }

        @Override
        public Long leftPushAll(Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long leftPushIfPresent(Object value) {
            return 0L;
        }

        @Override
        public Long rightPush(Object value, long timeout, TimeUnit unit) {
            return 0L;
        }

        @Override
        public Long rightPush(Object pivot, Object value) {
            return 0L;
        }

        @Override
        public Long rightPushAll(Object... values) {
            return 0L;
        }

        @Override
        public Long rightPushAll(Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long rightPushIfPresent(Object value) {
            return 0L;
        }

        @Override
        public Object leftPop(long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object rightPop(long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object rpoplpush(String dstKey) {
            return null;
        }

        @Override
        public Object rpoplpush(String dstKey, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Long remove(long count, Object value) {
            return 0L;
        }

        @Override
        public Long leftSize() {
            return 0L;
        }

        @Override
        public Object index(long index) {
            return null;
        }

        @Override
        public void set(Object value, long index) {}

        @Override
        public void trim(long start, long end) {}

        @Override
        public Long keepStyled(long l, boolean b) {
            return 0L;
        }

        @Override
        public Long keepStyled(long start, long end, boolean keepTtl) {
            return 0L;
        }

        @Override
        public Long rightPushOrigin(Object value, long timeout, TimeUnit unit, boolean b) {
            return 0L;
        }

        @Override
        public Long rightPushDestination(Object value, long timeout, TimeUnit unit, boolean b) {
            return 0L;
        }

        @Override
        public Object leftPopAndRightPush(String dstKey) {
            return null;
        }

        @Override
        public Object leftPopAndRightPush(String dstKey, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object rightPopAndLeftPush(String dstKey) {
            return null;
        }

        @Override
        public Object rightPopAndLeftPush(String dstKey, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Object rightPopAndLeftPush(String dstKey, long timeout, TimeUnit unit, boolean b) {
            return null;
        }

        @Override
        public List<Object> range(long start, long end) {
            return Collections.emptyList();
        }
    }

    private class LocalCacheSetOperations implements SetOperations<String, Object> {
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheSetOperations(LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public Set<Object> members(String key) {
            if (!enabled) return Collections.emptySet();
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return Collections.emptySet();
            try {
                Set<?> set = objMapper.readValue(cache.getCacheValue(), Set.class);
                return new LinkedHashSet<>(set);
            } catch (Exception e) {
                return Collections.emptySet();
            }
        }

        @Override
        public Long add(String key, Object... values) {
            if (!enabled) return 0L;
            LocalCache cache = mapper.findByKey(key);
            Set<Object> set = new HashSet<>();
            if (cache != null && !cache.isExpired()) {
                try {
                    set = objMapper.readValue(cache.getCacheValue(), Set.class);
                } catch (Exception e) {
                }
            }
            long added = 0;
            for (Object v : values) {
                if (set.add(v)) added++;
            }
            LocalCache newCache = new LocalCache();
            newCache.setCacheKey(key);
            newCache.setCacheValue(toJson(set));
            newCache.setExpireTime(cache != null ? cache.getExpireTime() : null);
            mapper.save(newCache);
            return added;
        }

        @Override
        public Long remove(String key, Object... values) {
            if (!enabled) return 0L;
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return 0L;
            try {
                Set<?> set = objMapper.readValue(cache.getCacheValue(), Set.class);
                long removed = 0;
                for (Object v : values) {
                    if (set.remove(v)) removed++;
                }
                LocalCache newCache = new LocalCache();
                newCache.setCacheKey(key);
                newCache.setCacheValue(toJson(set));
                newCache.setExpireTime(cache.getExpireTime());
                mapper.save(newCache);
                return removed;
            } catch (Exception e) {
                return 0L;
            }
        }

        @Override
        public Object pop(String key) {
            if (!enabled) return null;
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return null;
            try {
                Set<?> set = objMapper.readValue(cache.getCacheValue(), Set.class);
                if (set.isEmpty()) return null;
                Iterator<?> it = set.iterator();
                Object result = it.next();
                it.remove();
                LocalCache newCache = new LocalCache();
                newCache.setCacheKey(key);
                newCache.setCacheValue(toJson(set));
                newCache.setExpireTime(cache.getExpireTime());
                mapper.save(newCache);
                return result;
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        public Long size(String key) {
            if (!enabled) return 0L;
            return (long) members(key).size();
        }

        @Override
        public Set<Object> intersect(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> intersect(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> union(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> union(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> difference(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> difference(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Boolean isMember(String key, Object o) {
            if (!enabled) return false;
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return false;
            try {
                Set<?> set = objMapper.readValue(cache.getCacheValue(), Set.class);
                return set.contains(o);
            } catch (Exception e) {
                return false;
            }
        }

        @Override
        public Object randomMember(String key) {
            if (!enabled) return null;
            Set<Object> set = members(key);
            if (set.isEmpty()) return null;
            Random random = new Random();
            List<Object> list = new ArrayList<>(set);
            return list.get(random.nextInt(list.size()));
        }

        @Override
        public Set<Object> distinctRandomMembers(String key, long count) {
            return Collections.emptySet();
        }

        @Override
        public List<Object> randomMembers(String key, long count) {
            return Collections.emptyList();
        }

        @Override
        public Long move(String key, int dbIndex, String targetKey) {
            return 0L;
        }

        @Override
        public Boolean randomMember() {
            return false;
        }

        @Override
        public Set<Object> getOperations() {
            return Collections.emptySet();
        }

        @Override
        public Long add(String key, Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long remove(String key, Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long keepStyled(long l, boolean b) {
            return 0L;
        }

        @Override
        public Double incrementScore(String key, Object o, double v) {
            return null;
        }

        @Override
        public Double score(String key, Object o) {
            return null;
        }

        @Override
        public Long rank(String key, Object o) {
            return null;
        }

        @Override
        public Long reverseRank(String key, Object o) {
            return null;
        }
    }

    private class LocalCacheBoundSetOperations implements BoundSetOperations<String, Object> {
        private final String key;
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheBoundSetOperations(String key, LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.key = key;
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public Set<Object> members() {
            LocalCacheSetOperations ops = new LocalCacheSetOperations(mapper, objMapper, enabled);
            return ops.members(key);
        }

        @Override
        public Long add(Object... values) {
            LocalCacheSetOperations ops = new LocalCacheSetOperations(mapper, objMapper, enabled);
            return ops.add(key, values);
        }

        @Override
        public Long remove(Object... values) {
            LocalCacheSetOperations ops = new LocalCacheSetOperations(mapper, objMapper, enabled);
            return ops.remove(key, values);
        }

        @Override
        public Object pop() {
            LocalCacheSetOperations ops = new LocalCacheSetOperations(mapper, objMapper, enabled);
            return ops.pop(key);
        }

        @Override
        public Long size() {
            LocalCacheSetOperations ops = new LocalCacheSetOperations(mapper, objMapper, enabled);
            return ops.size(key);
        }

        @Override
        public RedisOperations<String, Object> getOperations() {
            return LocalCacheRedisTemplate.this;
        }

        @Override
        public Object pop(long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Set<Object> intersect(String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> intersect(Collection<String> keys) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> union(String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> union(Collection<String> keys) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> difference(String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> difference(Collection<String> keys) {
            return Collections.emptySet();
        }

        @Override
        public Long move(String targetKey, int dbIndex) {
            return 0L;
        }

        @Override
        public Object randomMember() {
            LocalCacheSetOperations ops = new LocalCacheSetOperations(mapper, objMapper, enabled);
            return ops.randomMember(key);
        }

        @Override
        public Set<Object> distinctRandomMembers(long count) {
            return Collections.emptySet();
        }

        @Override
        public List<Object> randomMembers(long count) {
            return Collections.emptyList();
        }

        @Override
        public Boolean isMember(Object o) {
            LocalCacheSetOperations ops = new LocalCacheSetOperations(mapper, objMapper, enabled);
            return ops.isMember(key, o);
        }

        @Override
        public Long add(Collection<Object> values) {
            return 0L;
        }

        @Override
        public Long remove(Collection<Object> values) {
            return 0L;
        }
    }

    private class LocalCacheZSetOperations implements ZSetOperations<String, Object> {
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheZSetOperations(LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public Boolean add(String key, Object value, double score) {
            return false;
        }

        @Override
        public Long add(String key, Set<TypedTuple<Object>> tuples) {
            return 0L;
        }

        @Override
        public Long remove(String key, Object... values) {
            return 0L;
        }

        @Override
        public Double incrementScore(String key, Object value, double delta) {
            return null;
        }

        @Override
        public Double score(String key, Object o) {
            return null;
        }

        @Override
        public Long rank(String key, Object o) {
            return null;
        }

        @Override
        public Long reverseRank(String key, Object o) {
            return null;
        }

        @Override
        public Set<Object> range(String key, long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> rangeByScore(String key, double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> rangeByScore(String key, double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> rangeWithScores(String key, long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> rangeByScoreWithScores(String key, double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> rangeByScoreWithScores(String key, double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> reverseRange(String key, long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> reverseRangeByScore(String key, double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> reverseRangeByScore(String key, double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> reverseRangeWithScores(String key, long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> reverseRangeByScoreWithScores(String key, double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> reverseRangeByScoreWithScores(String key, double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Long count(String key, double min, double max) {
            return 0L;
        }

        @Override
        public Long size(String key) {
            return 0L;
        }

        @Override
        public Long zCard(String key) {
            return 0L;
        }

        @Override
        public Double score(String key, Object value, Double aDefault) {
            return null;
        }

        @Override
        public Set<Set<Object>> intersect(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Set<Object>> intersect(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Set<Object>> union(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Set<Object>> union(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Set<Object>> difference(String key, String key1) {
            return Collections.emptySet();
        }

        @Override
        public Set<Set<Object>> difference(String key, Collection<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Cursor<TypedTuple<Object>> scan(String key, ScanOptions options) {
            return null;
        }

        @Override
        public Long add(String key, Collection<TypedTuple<Object>> tuples) {
            return 0L;
        }

        @Override
        public Set<Object> getOperations() {
            return Collections.emptySet();
        }
    }

    private class LocalCacheBoundZSetOperations implements BoundZSetOperations<String, Object> {
        private final String key;
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheBoundZSetOperations(String key, LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.key = key;
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public Boolean add(Object value, double score) {
            return false;
        }

        @Override
        public Long add(Set<TypedTuple<Object>> tuples) {
            return 0L;
        }

        @Override
        public Long remove(Object... values) {
            return 0L;
        }

        @Override
        public Double incrementScore(Object value, double delta) {
            return null;
        }

        @Override
        public Double score(Object value) {
            return null;
        }

        @Override
        public Long rank(Object value) {
            return null;
        }

        @Override
        public Long reverseRank(Object value) {
            return null;
        }

        @Override
        public Set<Object> range(long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> rangeByScore(double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> rangeByScore(double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> rangeWithScores(long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> rangeByScoreWithScores(double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> rangeByScoreWithScores(double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> reverseRange(long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> reverseRangeByScore(double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<Object> reverseRangeByScore(double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> reverseRangeWithScores(long start, long end) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> reverseRangeByScoreWithScores(double min, double max) {
            return Collections.emptySet();
        }

        @Override
        public Set<TypedTuple<Object>> reverseRangeByScoreWithScores(double min, double max, long offset, long count) {
            return Collections.emptySet();
        }

        @Override
        public Long count(double min, double max) {
            return 0L;
        }

        @Override
        public Long size() {
            return 0L;
        }

        @Override
        public Long zCard() {
            return 0L;
        }

        @Override
        public Double score(Object value, Double aDefault) {
            return null;
        }

        @Override
        public Set<Set<Object>> intersect(Set<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Set<Object>> union(Set<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Set<Set<Object>> difference(Set<String> strings) {
            return Collections.emptySet();
        }

        @Override
        public Cursor<TypedTuple<Object>> scan(ScanOptions options) {
            return null;
        }

        @Override
        public RedisOperations<String, Object> getOperations() {
            return LocalCacheRedisTemplate.this;
        }

        @Override
        public Long add(Collection<TypedTuple<Object>> tuples) {
            return 0L;
        }

        @Override
        public Double getScore(Object value) {
            return null;
        }

        @Override
        public Long rank(double v) {
            return null;
        }

        @Override
        public Long reverseRank(double v) {
            return null;
        }
    }

    private class LocalCacheHashOperations implements HashOperations<String, Object, Object> {
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheHashOperations(LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public Long put(String key, Object hashKey, Object value) {
            if (!enabled) return 0L;
            LocalCache cache = mapper.findByKey(key);
            Map<Object, Object> map = new HashMap<>();
            if (cache != null && !cache.isExpired()) {
                try {
                    map = objMapper.readValue(cache.getCacheValue(), Map.class);
                } catch (Exception e) {
                }
            }
            map.put(hashKey, value);
            LocalCache newCache = new LocalCache();
            newCache.setCacheKey(key);
            newCache.setCacheValue(toJson(map));
            newCache.setExpireTime(cache != null ? cache.getExpireTime() : null);
            mapper.save(newCache);
            return 1L;
        }

        @Override
        public Long put(String key, Map<Object, Object> map) {
            if (!enabled) return 0L;
            LocalCache cache = mapper.findByKey(key);
            LocalCache newCache = new LocalCache();
            newCache.setCacheKey(key);
            newCache.setCacheValue(toJson(map));
            newCache.setExpireTime(cache != null ? cache.getExpireTime() : null);
            mapper.save(newCache);
            return (long) map.size();
        }

        @Override
        public void putAll(String key, Map<Object, Object> map) {
            if (!enabled) return;
            LocalCache cache = mapper.findByKey(key);
            LocalCache newCache = new LocalCache();
            newCache.setCacheKey(key);
            newCache.setCacheValue(toJson(map));
            newCache.setExpireTime(cache != null ? cache.getExpireTime() : null);
            mapper.save(newCache);
        }

        @Override
        public Boolean putIfAbsent(String key, Object hashKey, Object value) {
            if (!enabled) return false;
            Object existing = get(key, hashKey);
            if (existing == null) {
                put(key, hashKey, value);
                return true;
            }
            return false;
        }

        @Override
        public Object get(String key, Object hashKey) {
            if (!enabled) return null;
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return null;
            try {
                Map<?, ?> map = objMapper.readValue(cache.getCacheValue(), Map.class);
                return map.get(hashKey);
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        public Boolean hasKey(String key, Object hashKey) {
            if (!enabled) return false;
            return get(key, hashKey) != null;
        }

        @Override
        public Long delete(String key, Object... hashKeys) {
            if (!enabled) return 0L;
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return 0L;
            try {
                Map<?, ?> map = objMapper.readValue(cache.getCacheValue(), Map.class);
                long removed = 0;
                for (Object k : hashKeys) {
                    if (map.remove(k) != null) removed++;
                }
                LocalCache newCache = new LocalCache();
                newCache.setCacheKey(key);
                newCache.setCacheValue(toJson(map));
                newCache.setExpireTime(cache.getExpireTime());
                mapper.save(newCache);
                return removed;
            } catch (Exception e) {
                return 0L;
            }
        }

        @Override
        public Long size(String key) {
            if (!enabled) return 0L;
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return 0L;
            try {
                Map<?, ?> map = objMapper.readValue(cache.getCacheValue(), Map.class);
                return (long) map.size();
            } catch (Exception e) {
                return 0L;
            }
        }

        @Override
        public Map<Object, Object> entries(String key) {
            if (!enabled) return Collections.emptyMap();
            LocalCache cache = mapper.findByKey(key);
            if (cache == null || cache.isExpired()) return Collections.emptyMap();
            try {
                return objMapper.readValue(cache.getCacheValue(), Map.class);
            } catch (Exception e) {
                return Collections.emptyMap();
            }
        }

        @Override
        public Boolean hasKey(String key) {
            return false;
        }

        @Override
        public Map<Object, Object> scan(String key, ScanOptions options) {
            return Collections.emptyMap();
        }

        @Override
        public Long put(String key, Object hashKey, Object value, long timeout, TimeUnit unit) {
            return put(key, hashKey, value);
        }

        @Override
        public Object putIfAbsent(String key, Object hashKey, Object value, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Set<Object> keys(String key) {
            if (!enabled) return Collections.emptySet();
            Map<Object, Object> map = entries(key);
            return map.keySet();
        }

        @Override
        public List<Object> values(String key) {
            if (!enabled) return Collections.emptyList();
            Map<Object, Object> map = entries(key);
            return new ArrayList<>(map.values());
        }

        @Override
        public Long increment(String key, Object hashKey, long delta) {
            if (!enabled) return 0L;
            Object existing = get(key, hashKey);
            long newValue = delta;
            if (existing != null) {
                try {
                    newValue = Long.parseLong(existing.toString()) + delta;
                } catch (NumberFormatException e) {
                    newValue = delta;
                }
            }
            put(key, hashKey, String.valueOf(newValue));
            return newValue;
        }

        @Override
        public Double increment(String key, Object hashKey, double delta) {
            if (!enabled) return 0.0;
            Object existing = get(key, hashKey);
            double newValue = delta;
            if (existing != null) {
                try {
                    newValue = Double.parseDouble(existing.toString()) + delta;
                } catch (NumberFormatException e) {
                    newValue = delta;
                }
            }
            put(key, hashKey, String.valueOf(newValue));
            return newValue;
        }

        @Override
        public Long decrement(String key, Object hashKey, long delta) {
            return increment(key, hashKey, -delta);
        }

        @Override
        public RedisOperations<String, Object> getOperations() {
            return LocalCacheRedisTemplate.this;
        }
    }

    private class LocalCacheBoundHashOperations implements BoundHashOperations<String, Object, Object> {
        private final String key;
        private final LocalCacheMapper mapper;
        private final ObjectMapper objMapper;
        private final boolean enabled;

        LocalCacheBoundHashOperations(String key, LocalCacheMapper mapper, ObjectMapper objMapper, boolean enabled) {
            this.key = key;
            this.mapper = mapper;
            this.objMapper = objMapper;
            this.enabled = enabled;
        }

        @Override
        public String getKey() {
            return key;
        }

        @Override
        public Long put(Object hashKey, Object value) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.put(key, hashKey, value);
        }

        @Override
        public Long put(Map<Object, Object> map) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.put(key, map);
        }

        @Override
        public Boolean putIfAbsent(Object hashKey, Object value) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.putIfAbsent(key, hashKey, value);
        }

        @Override
        public Object get(Object hashKey) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.get(key, hashKey);
        }

        @Override
        public Boolean hasKey(Object hashKey) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.hasKey(key, hashKey);
        }

        @Override
        public Long delete(Object... hashKeys) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.delete(key, hashKeys);
        }

        @Override
        public Long size() {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.size(key);
        }

        @Override
        public Map<Object, Object> entries() {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.entries(key);
        }

        @Override
        public RedisOperations<String, Object> getOperations() {
            return LocalCacheRedisTemplate.this;
        }

        @Override
        public Long put(Object hashKey, Object value, long timeout, TimeUnit unit) {
            return 0L;
        }

        @Override
        public Object putIfAbsent(Object hashKey, Object value, long timeout, TimeUnit unit) {
            return null;
        }

        @Override
        public Set<Object> keys() {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.keys(key);
        }

        @Override
        public List<Object> values() {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.values(key);
        }

        @Override
        public Map<Object, Object> scan(ScanOptions options) {
            return Collections.emptyMap();
        }

        @Override
        public Long increment(Object hashKey, long delta) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.increment(key, hashKey, delta);
        }

        @Override
        public Double increment(Object hashKey, double delta) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.increment(key, hashKey, delta);
        }

        @Override
        public Long decrement(Object hashKey, long delta) {
            LocalCacheHashOperations ops = new LocalCacheHashOperations(mapper, objMapper, enabled);
            return ops.decrement(key, hashKey, delta);
        }

        @Override
        public Boolean hasKey(Object hashKey, Boolean aDefault) {
            return hasKey(hashKey);
        }
    }
}
