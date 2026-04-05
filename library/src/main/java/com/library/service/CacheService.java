package com.library.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import java.util.Collections;

/**
 * 通用缓存服务类
 * 提供统一的缓存操作方法，支持先读缓存再读数据库的策略
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 获取缓存数据，如果不存在则从数据库获取并缓存
     * @param cacheKey 缓存键
     * @param cacheDuration 缓存时长
     * @param databaseSupplier 数据库查询方法
     * @param clazz 返回值类型
     * @return 缓存或数据库中的数据
     */
    public <T> T getWithCache(String cacheKey, Duration cacheDuration, Supplier<T> databaseSupplier, Class<T> clazz) {
        try {
            // 1. 先从Redis获取
            String cachedData = redisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                log.debug("Cache hit for key: {}", cacheKey);
                return objectMapper.readValue(cachedData, clazz);
            }

            // 2. Redis没有，从数据库获取
            log.debug("Cache miss for key: {}, querying database", cacheKey);
            T data = databaseSupplier.get();

            // 3. 将结果缓存到Redis
            if (data != null) {
                String jsonData = objectMapper.writeValueAsString(data);
                redisTemplate.opsForValue().set(cacheKey, jsonData, cacheDuration);
                log.debug("Data cached for key: {}", cacheKey);
            }

            return data;
        } catch (Exception e) {
            log.error("Cache operation failed for key: {}, error: {}", cacheKey, e.getMessage());
            // 缓存失败时直接返回数据库数据
            return databaseSupplier.get();
        }
    }

    /**
     * 获取缓存列表数据，如果不存在则从数据库获取并缓存
     * @param cacheKey 缓存键
     * @param cacheDuration 缓存时长
     * @param databaseSupplier 数据库查询方法
     * @param clazz 列表元素类型
     * @return 缓存或数据库中的数据列表
     */
    public <T> List<T> getListWithCache(String cacheKey, Duration cacheDuration, Supplier<List<T>> databaseSupplier, Class<T> clazz) {
        try {
            // 1. 先从Redis获取
            String cachedData = redisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                log.debug("Cache hit for list key: {}", cacheKey);
                return objectMapper.readValue(cachedData, objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
            }

            // 2. Redis没有，从数据库获取
            log.debug("Cache miss for list key: {}, querying database", cacheKey);
            List<T> data = databaseSupplier.get();

            // 3. 将结果缓存到Redis
            if (data != null && !data.isEmpty()) {
                String jsonData = objectMapper.writeValueAsString(data);
                redisTemplate.opsForValue().set(cacheKey, jsonData, cacheDuration);
                log.debug("List data cached for key: {}", cacheKey);
            }

            return data;
        } catch (Exception e) {
            log.error("Cache operation failed for list key: {}, error: {}", cacheKey, e.getMessage());
            // 缓存失败时直接返回数据库数据
            return databaseSupplier.get();
        }
    }

    /**
     * 删除缓存
     * @param cacheKey 缓存键
     */
    public void deleteCache(String cacheKey) {
        try {
            redisTemplate.delete(cacheKey);
            log.debug("Cache deleted for key: {}", cacheKey);
        } catch (Exception e) {
            log.error("Failed to delete cache for key: {}, error: {}", cacheKey, e.getMessage());
        }
    }

    /**
     * 批量删除缓存
     * @param cacheKeys 缓存键列表
     */
    public void deleteCache(String... cacheKeys) {
        try {
            redisTemplate.delete(List.of(cacheKeys));
            log.debug("Cache deleted for keys: {}", (Object) cacheKeys);
        } catch (Exception e) {
            log.error("Failed to delete cache for keys: {}, error: {}", cacheKeys, e.getMessage());
        }
    }

    /**
     * 获取缓存数据
     * @param cacheKey 缓存键
     * @return 缓存数据，如果不存在返回null
     */
    public String getCache(String cacheKey) {
        try {
            return redisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            log.error("Failed to get cache for key: {}, error: {}", cacheKey, e.getMessage());
            return null;
        }
    }

    /**
     * 批量删除符合指定前缀的缓存键
     * @param pattern 缓存键前缀，如 "user:info:profile:"
     */
    public void deleteCacheByPattern(String pattern) {
        try {
            var keys = redisTemplate.keys(pattern + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("Cache deleted for pattern: {}, count: {}", pattern, keys.size());
            }
        } catch (Exception e) {
            log.error("Failed to delete cache by pattern: {}, error: {}", pattern, e.getMessage());
        }
    }

    /**
     * 设置缓存
     * @param cacheKey 缓存键
     * @param data 数据
     * @param cacheDuration 缓存时长
     */
    public <T> void setCache(String cacheKey, T data, Duration cacheDuration) {
        try {
            String jsonData = objectMapper.writeValueAsString(data);
            redisTemplate.opsForValue().set(cacheKey, jsonData, cacheDuration);
            log.debug("Data cached for key: {}", cacheKey);
        } catch (Exception e) {
            log.error("Failed to set cache for key: {}, error: {}", cacheKey, e.getMessage());
        }
    }

    /**
     * 执行Lua脚本进行原子性座位预约检查
     * @param seatId 座位ID
     * @param userId 用户ID
     * @param startTime 开始时间戳
     * @param endTime 结束时间戳
     * @param lockExpireSeconds 锁定过期时间(秒)
     * @param date 日期字符串 (yyyy-MM-dd)
     * @param startHour 开始小时
     * @param endHour 结束小时
     * @param reservationExpireSeconds 预约记录过期时间(秒)
     * @return 0: 成功预约, 1: 其他用户时间冲突, 2: 当前用户已预约此时间段, 3: 其他错误
     */
    public Long executeSeatReservationScript(Integer seatId, String userId, long startTime, long endTime,
                                           long lockExpireSeconds, String date, int startHour, int endHour, long reservationExpireSeconds) {
        try {
            String script = loadLuaScript("scripts/seat_reservation.lua");
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(script);
            redisScript.setResultType(Long.class);

            // 使用秒级时间戳，与startTime/endTime保持一致
            long currentTimeSeconds = System.currentTimeMillis() / 1000;

            List<String> keys = Collections.singletonList("seat:reservation:" + seatId);
            List<String> args = List.of(
                userId,
                String.valueOf(startTime),
                String.valueOf(endTime),
                String.valueOf(lockExpireSeconds),
                String.valueOf(currentTimeSeconds),  // 使用秒级时间戳，与startTime/endTime保持一致
                date,
                String.valueOf(startHour),
                String.valueOf(endHour),
                String.valueOf(reservationExpireSeconds)
            );

            Long result = redisTemplate.execute(redisScript, keys, args.toArray());
            log.debug("Seat reservation script result: {} for seatId: {}, userId: {}, timeSlot: {}-{}",
                     result, seatId, userId, startHour, endHour);
            return result;
        } catch (Exception e) {
            log.error("Failed to execute seat reservation script: {} | StackTrace: {}", e.getMessage(), e.getStackTrace());
            return 3L; // 返回错误状态
        }
    }


    /**
     * 释放座位预约锁定
     * @param seatId 座位ID
     * @param userId 用户ID
     * @param date 日期字符串 (yyyy-MM-dd)
     * @param startHour 开始小时
     * @param endHour 结束小时
     * @return 是否成功释放
     */
    public Boolean releaseSeatReservationLock(Integer seatId, String userId, String date, int startHour, int endHour) {
        try {
            String timeSlotKey = date + ":" + startHour + "-" + endHour;
            String lockKey = "seat:lock:" + seatId + ":" + timeSlotKey;
            String lockValue = redisTemplate.opsForValue().get(lockKey);
            if (lockValue != null && lockValue.equals(userId)) {
                redisTemplate.delete(lockKey);
                log.debug("Released seat reservation lock for seatId: {}, userId: {}, timeSlot: {}",
                         seatId, userId, timeSlotKey);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Failed to release seat reservation lock: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 释放座位预约锁定 (向后兼容方法)
     * @deprecated 请使用带时间段参数的方法
     */
    @Deprecated
    public Boolean releaseSeatReservationLock(Integer seatId, String userId) {
        // 这个方法保留用于向后兼容，实际应该传入具体的时间段参数
        log.warn("Using deprecated releaseSeatReservationLock method without time slot parameters");
        return false;
    }

    /**
     * 加载Lua脚本
     */
    private String loadLuaScript(String scriptPath) {
        try {
            ClassPathResource resource = new ClassPathResource(scriptPath);
            return new String(resource.getInputStream().readAllBytes());
        } catch (Exception e) {
            log.error("Failed to load Lua script: {}", scriptPath);
            throw new RuntimeException("Lua script not found: " + scriptPath);
        }
    }
}

