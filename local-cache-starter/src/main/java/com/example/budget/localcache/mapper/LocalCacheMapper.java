package com.example.budget.localcache.mapper;

import com.example.budget.localcache.entity.LocalCache;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface LocalCacheMapper {

    @Select("SELECT * FROM local_cache WHERE cache_key = #{cacheKey}")
    LocalCache findByKey(@Param("cacheKey") String cacheKey);

    @Select("SELECT * FROM local_cache")
    List<LocalCache> findAll();

    @Insert("INSERT INTO local_cache (cache_key, cache_value, expire_time, created_at, updated_at) " +
            "VALUES (#{cacheKey}, #{cacheValue}, #{expireTime}, NOW(), NOW()) " +
            "ON CONFLICT (cache_key) DO UPDATE SET " +
            "cache_value = #{cacheValue}, expire_time = #{expireTime}, updated_at = NOW()")
    int save(LocalCache localCache);

    @Delete("DELETE FROM local_cache WHERE cache_key = #{cacheKey}")
    int deleteByKey(@Param("cacheKey") String cacheKey);

    @Delete("<script>" +
            "DELETE FROM local_cache WHERE cache_key IN " +
            "<foreach item='item' index='index' collection='keys' open='(' separator=',' close=')'>" +
            "#{item}" +
            "</foreach>" +
            "</script>")
    int deleteByKeys(@Param("keys") List<String> keys);

    @Select("SELECT * FROM local_cache WHERE expire_time > 0 AND expire_time < #{currentTime}")
    List<LocalCache> findExpired(@Param("currentTime") long currentTime);

    @Delete("DELETE FROM local_cache WHERE expire_time > 0 AND expire_time < #{currentTime}")
    int deleteExpired(@Param("currentTime") long currentTime);

    @Select("SELECT COUNT(*) FROM local_cache")
    long count();

    @Update("UPDATE local_cache SET expire_time = #{expireTime}, updated_at = NOW() WHERE cache_key = #{cacheKey}")
    int updateExpireTime(@Param("cacheKey") String cacheKey, @Param("expireTime") Long expireTime);
}
