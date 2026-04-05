package com.library.utils;

import java.time.Duration;

public class RedisConstants {
    // 登录相关
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 36000L;

    // ==================== 数据缓存键常量 ====================

    // 用户缓存
    public static final String CACHE_USER_PROFILE_KEY = "user:info:profile:";

    // 座位缓存
    public static final String CACHE_SEATS_ALL_KEY = "seats:all";
    public static final String CACHE_SEAT_KEY = "seat:";

    // 房间缓存
    public static final String CACHE_ROOMS_ALL_KEY = "rooms:all";
    public static final String CACHE_ROOMS_STATUS_KEY = "rooms:status:";

    // 预约缓存
    public static final String CACHE_RESERVATIONS_USER_KEY = "reservations:user:";
    public static final String CACHE_RESERVATION_EARLIEST_KEY = "reservation:earliest:";
    public static final String CACHE_RESERVATIONS_ALL_KEY = "reservations:all";

    // 举报缓存
    public static final String CACHE_REPORTS_ALL_KEY = "reports:all";
    public static final String CACHE_REPORTS_REPORTER_KEY = "reports:reporter:";
    public static final String CACHE_REPORTS_REPORTED_KEY = "reports:reported:";

    // ==================== 缓存时间常量 ====================

    // 用户信息缓存时间 - 24小时
    public static final Duration CACHE_USER_PROFILE_TTL = Duration.ofHours(24);

    // 座位信息缓存时间 - 1小时
    public static final Duration CACHE_SEAT_TTL = Duration.ofHours(1);

    // 房间信息缓存时间 - 1小时
    public static final Duration CACHE_ROOM_TTL = Duration.ofHours(1);

    // 房间状态缓存时间 - 30分钟 (座位状态变化较快)
    public static final Duration CACHE_ROOM_STATUS_TTL = Duration.ofMinutes(30);

    // 预约信息缓存时间 - 5分钟 (预约操作频繁)
    public static final Duration CACHE_RESERVATION_TTL = Duration.ofMinutes(5);

    // 所有预约列表缓存时间 - 10分钟
    public static final Duration CACHE_RESERVATIONS_ALL_TTL = Duration.ofMinutes(10);

    // 举报信息缓存时间 - 5分钟 (管理操作适中)
    public static final Duration CACHE_REPORT_TTL = Duration.ofMinutes(5);

    // 所有举报列表缓存时间 - 10分钟
    public static final Duration CACHE_REPORTS_ALL_TTL = Duration.ofMinutes(10);
}
