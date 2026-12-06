package com.example.app.config

import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration



@Service
class ManualCacheService(private val redisTemplate: StringRedisTemplate) {
    fun setCache(key: String, value: String, ttl: Duration = Duration.ofMinutes(10)) {
        redisTemplate.opsForValue().set(key, value, ttl)
    }


    fun getCache(key: String): String? {
        return redisTemplate.opsForValue().get(key)
    }


    fun deleteCache(key: String) {
        redisTemplate.delete(key)
    }

}
