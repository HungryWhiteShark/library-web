package com.example.app.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.boot.CommandLineRunner



@Configuration
class RedisCheckConfig {
    @Bean
    fun redisPingCheck(redisTemplate: StringRedisTemplate) = CommandLineRunner {
        val pong = redisTemplate.connectionFactory?.connection?.ping()
        println("Redis PING response: $pong")
    }
}
