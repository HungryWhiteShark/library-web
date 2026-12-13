package com.example.app.config

import com.example.app.utils.LogUtils
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import tools.jackson.core.JacksonException
import java.time.Duration



@Service
class ManualCacheService(private val redisTemplate: StringRedisTemplate, private val mapper: ObjectMapper) {
    private val log = LoggerFactory.getLogger(ManualCacheService::class.java)

    fun<T: Any> setCache(key: String, value: T, ttl: Duration = Duration.ofMinutes(10)) {
        try {
            val serialized = if (value is String) value else mapper.writeValueAsString(value)
            redisTemplate.opsForValue().set(key, serialized, ttl)
        }
        catch (e: Exception) {
            LogUtils.logError(e.message.toString())
        }

    }


    fun<T> getCache(key: String, clazz: Class<T>): T? {
        return try {
            val raw = redisTemplate.opsForValue().get(key) ?: return null
            mapper.readValue(raw, clazz)
        }
        catch (e: JacksonException) {
            deleteCache(key)
            LogUtils.logError("Failed to deserialize cache key ${key}, ${e.message}")
            null
        }
    }


    fun deleteCache(key: String) {
        try {
            redisTemplate.delete(key)
        }
        catch (e: Exception) {
            LogUtils.logError("Failed to delete cache key ${key}, ${e.message}")
        }
    }

}
