package com.example.medicinedemo.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/redis")
@RequiredArgsConstructor
@Slf4j
public class RedisTestController {

    private final RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/keys")
    public Set<String> getAllKeys() {
        log.info("🔑 Getting all Redis keys");
        return redisTemplate.keys("*");
    }

    @GetMapping("/keys/pattern/{pattern}")
    public Set<String> getKeysByPattern(@PathVariable String pattern) {
        log.info("🔑 Getting Redis keys with pattern: {}", pattern);
        return redisTemplate.keys(pattern);
    }

    @DeleteMapping("/keys/{key}")
    public String deleteKey(@PathVariable String key) {
        log.info("🗑️ Deleting Redis key: {}", key);
        Boolean deleted = redisTemplate.delete(key);
        return deleted ? "Key deleted: " + key : "Key not found: " + key;
    }

    @GetMapping("/key/{key}")
    public Object getKeyValue(@PathVariable String key) {
        log.info("🔍 Getting Redis key: {}", key);
        return redisTemplate.opsForValue().get(key);
    }
}