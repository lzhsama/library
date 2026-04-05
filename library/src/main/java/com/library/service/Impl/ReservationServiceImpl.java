package com.library.service.Impl;

import com.library.dto.request.Reservation.ReservationBulkCreate;
import com.library.dto.request.Reservation.ReservationCreate;
import com.library.dto.request.Reservation.ReservationProfile;
import com.library.dto.request.Reservation.ReservationSignIn;
import com.library.dto.request.Reservation.ReservationTimeUpdate;
import com.library.dto.request.Reservation.UserReservationStatistics;
import com.library.dto.request.Seat.SeatProfile;
import com.library.dto.request.User.UserRegisterRes;
import com.library.entity.*;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.mapper.*;
import com.library.service.CacheService;
import com.library.service.ReservationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import static com.library.utils.RedisConstants.*;
import com.library.utils.LocationUtils;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private RoomMapper roomMapper;


    @Override
    @Transactional
    public ReservationProfile createReservation(ReservationCreate reservationCreate, String userId) {
        // 构造 start_time 和 end_time
        LocalDateTime startTime = parseDateTime(reservationCreate.getDate(), reservationCreate.getStartHour());
        LocalDateTime endTime = parseDateTime(reservationCreate.getDate(), reservationCreate.getEndHour());

        // 转换为时间戳用于Redis操作
        long startTimestamp = startTime.toEpochSecond(java.time.ZoneOffset.ofHours(8)); // 东八区
        long endTimestamp = endTime.toEpochSecond(java.time.ZoneOffset.ofHours(8));

        // 计算预约记录的过期时间（从现在到预约结束的时间）
        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long reservationExpireSeconds = endTimestamp - currentTimeSeconds;
        if (reservationExpireSeconds <= 0) {
            throw new BusinessException("预约时间不能早于当前时间");
        }

        // 使用Redis Lua脚本进行原子性预约检查和锁定
        Long scriptResult = cacheService.executeSeatReservationScript(
                reservationCreate.getSeatId(),
                userId,
                startTimestamp,
                endTimestamp,
                300L, // 锁定5分钟超时
                reservationCreate.getDate(),
                reservationCreate.getStartHour(),
                reservationCreate.getEndHour(),
                reservationExpireSeconds); // 预约记录过期时间

        if (scriptResult == null) {
            throw new BusinessException("系统繁忙，请稍后重试");
        }

        if (scriptResult == 1L) {
            throw new BusinessException("该时间段已被预约");
        }

        if (scriptResult == 2L) {
            throw new BusinessException("您已预约此时间段，请勿重复预约");
        }

        if (scriptResult == 3L) {
            throw new BusinessException("预约失败，请重试");
        }

        try {
            // 再次进行数据库级别的冲突检查（双重保障）
            Reservation conflict = reservationMapper.selectConflictReservation(
                    reservationCreate.getSeatId(), null, startTime, endTime);
            if (conflict != null) {
                // 释放Redis锁定
                cacheService.releaseSeatReservationLock(reservationCreate.getSeatId(), userId,
                    reservationCreate.getDate(), reservationCreate.getStartHour(), reservationCreate.getEndHour());
                throw new BusinessException("该时间段已被预约");
            }

            // 创建预约
            Reservation reservation = new Reservation();
            reservation.setUserId(userId);
            reservation.setSeatId(reservationCreate.getSeatId());
            reservation.setRoomId(reservationCreate.getRoomId());
            reservation.setStartTime(startTime);
            reservation.setEndTime(endTime);
            reservation.setCreateTime(LocalDateTime.now());
            reservation.setStatus("active");

            reservationMapper.insert(reservation);

            // 用户预约次数 +1
            User user = userMapper.selectByUuid(userId);
            if (user == null) {
                throw new NotFoundException("用户不存在");
            }
            user.setReservationTimes((user.getReservationTimes() == null ? 0 : user.getReservationTimes()) + 1);
            userMapper.update(user);

            // 清除相关缓存
            cacheService.deleteCache(CACHE_RESERVATIONS_ALL_KEY, CACHE_RESERVATIONS_USER_KEY + userId, CACHE_RESERVATION_EARLIEST_KEY + userId);

            // 锁已经在Lua脚本中正确创建并设置了过期时间

            return convertToReservationProfile(reservation);

        } catch (Exception e) {
            // 如果数据库操作失败，删除刚刚创建的锁
            cacheService.releaseSeatReservationLock(reservationCreate.getSeatId(), userId,
                reservationCreate.getDate(), reservationCreate.getStartHour(), reservationCreate.getEndHour());
            throw e;
        }
    }

    @Override
    public List<ReservationProfile> getUserReservations(String userId) {
        String cacheKey = CACHE_RESERVATIONS_USER_KEY + userId;

        return cacheService.getListWithCache(cacheKey, CACHE_RESERVATION_TTL,
            () -> {
                List<Reservation> reservations = reservationMapper.selectByUserId(userId);
                return reservations.stream()
                        .map(this::convertToReservationProfile)
                        .collect(Collectors.toList());
            },
            ReservationProfile.class
        );
    }

    @Override
    @Transactional
    public ReservationProfile updateReservationStatus(Integer reservationId, String status) {
        if (!"active".equals(status) && !"canceled".equals(status) && !"completed".equals(status)) {
            throw new BusinessException("无效的状态值");
        }
        
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new NotFoundException("预约不存在");
        }
        
        reservationMapper.updateStatus(reservationId, status);
        reservation.setStatus(status);

        // 如果预约被取消或完成，删除对应的锁
        if ("canceled".equals(status) || "completed".equals(status)) {
            String date = reservation.getStartTime().toLocalDate().toString();
            int startHour = reservation.getStartTime().getHour();
            int endHour = reservation.getEndTime().getHour();
            cacheService.releaseSeatReservationLock(reservation.getSeatId(), reservation.getUserId(),
                date, startHour, endHour);
        }

        // 清除相关缓存
        String userId = reservation.getUserId();
        cacheService.deleteCache(CACHE_RESERVATIONS_ALL_KEY, CACHE_RESERVATIONS_USER_KEY + userId, CACHE_RESERVATION_EARLIEST_KEY + userId);

        return convertToReservationProfile(reservation);
    }

    @Override
    public ReservationProfile getEarliestActiveReservation(String userId) {
        String cacheKey = CACHE_RESERVATION_EARLIEST_KEY + userId;

        return cacheService.getWithCache(cacheKey, CACHE_RESERVATION_TTL,
            () -> {
                Reservation reservation = reservationMapper.selectEarliestActiveByUserId(userId);
                if (reservation == null) {
                    return null;
                }
                return convertToReservationProfile(reservation);
            },
            ReservationProfile.class
        );
    }

    @Override
    @Transactional
    public ReservationProfile updateReservationTime(Integer reservationId, ReservationTimeUpdate timeUpdate) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new NotFoundException("预约不存在");
        }

        LocalDateTime newStart = parseDateTime(timeUpdate.getDate(), timeUpdate.getStartHour());
        LocalDateTime newEnd = parseDateTime(timeUpdate.getDate(), timeUpdate.getEndHour());

        // 转换为时间戳用于Redis操作
        long newStartTimestamp = newStart.toEpochSecond(java.time.ZoneOffset.ofHours(8));
        long newEndTimestamp = newEnd.toEpochSecond(java.time.ZoneOffset.ofHours(8));

        // 计算新预约记录的过期时间
        long currentTimeSeconds = System.currentTimeMillis() / 1000;
        long newReservationExpireSeconds = newEndTimestamp - currentTimeSeconds;
        if (newReservationExpireSeconds <= 0) {
            throw new BusinessException("预约时间不能早于当前时间");
        }

        // 使用Redis Lua脚本进行原子性时间更新检查
        Long scriptResult = cacheService.executeSeatReservationScript(
                reservation.getSeatId(),
                reservation.getUserId(),
                newStartTimestamp,
                newEndTimestamp,
                300L, // 锁定5分钟超时
                timeUpdate.getDate(),
                timeUpdate.getStartHour(),
                timeUpdate.getEndHour(),
                newReservationExpireSeconds); // 新预约记录过期时间

        if (scriptResult == null) {
            throw new BusinessException("系统繁忙，请稍后重试");
        }

        if (scriptResult == 1L) {
            throw new BusinessException("该时间段已被预约");
        }

        if (scriptResult == 2L) {
            throw new BusinessException("您已预约此时间段，无法重复预约");
        }

        if (scriptResult == 3L) {
            throw new BusinessException("更新失败，请重试");
        }

        // 获取旧的预约时间，用于删除旧锁
        LocalDateTime oldStartTime = reservation.getStartTime();
        LocalDateTime oldEndTime = reservation.getEndTime();
        String oldDate = oldStartTime.toLocalDate().toString();
        int oldStartHour = oldStartTime.getHour();
        int oldEndHour = oldEndTime.getHour();

        try {
            // 再次进行数据库级别的冲突检查（双重保障）
            Reservation conflict = reservationMapper.selectConflictReservation(
                    reservation.getSeatId(), reservationId, newStart, newEnd);
            if (conflict != null) {
                // 释放Redis锁定
                cacheService.releaseSeatReservationLock(reservation.getSeatId(), reservation.getUserId(),
                    timeUpdate.getDate(), timeUpdate.getStartHour(), timeUpdate.getEndHour());
                throw new BusinessException("该时间段已被预约");
            }

            reservationMapper.updateTime(reservationId, newStart, newEnd);
            reservation.setStartTime(newStart);
            reservation.setEndTime(newEnd);

            // 删除旧时间段的锁
            cacheService.releaseSeatReservationLock(reservation.getSeatId(), reservation.getUserId(),
                oldDate, oldStartHour, oldEndHour);
            // 清除相关缓存
            String userId = reservation.getUserId();
            cacheService.deleteCache(CACHE_RESERVATIONS_ALL_KEY, CACHE_RESERVATIONS_USER_KEY + userId, CACHE_RESERVATION_EARLIEST_KEY + userId);
            // 新时间段的锁已经在Lua脚本中正确创建

            return convertToReservationProfile(reservation);

        } catch (Exception e) {
            // 如果数据库操作失败，释放Redis锁定
            cacheService.releaseSeatReservationLock(reservation.getSeatId(), reservation.getUserId(),
                timeUpdate.getDate(), timeUpdate.getStartHour(), timeUpdate.getEndHour());
            throw e;
        }
    }

    @Override
    @Transactional
    public Map<String, Object> signInReservation(Integer reservationId, String userId, ReservationSignIn signInRequest) {
        // 验证位置信息
        if (!validateLocationForSignIn(reservationId, signInRequest)) {
            throw new BusinessException("签到需要提供有效的GPS位置信息，且必须在签到范围内");
        }
        return performSignIn(reservationId, userId);
    }

    @Override
    @Transactional
    public Map<String, Object> signInReservationSimple(Integer reservationId, String userId) {
        // 简单签到跳过位置验证，直接进行签到
        return performSignIn(reservationId, userId);
    }

    /**
     * 验证签到位置信息
     */
    private boolean validateLocationForSignIn(Integer reservationId, ReservationSignIn signInRequest) {
        if (signInRequest == null || signInRequest.getUserLatitude() == null || signInRequest.getUserLongitude() == null) {
            return false;
        }

        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            return false;
        }

        Room room = roomMapper.selectById(reservation.getRoomId());
        if (room == null || room.getLatitude() == null || room.getLongitude() == null) {
            // 如果房间没有配置位置信息，则跳过位置验证
            return true;
        }

        // 计算距离
        double distance = LocationUtils.calculateDistance(room.getLatitude(), room.getLongitude(),
                signInRequest.getUserLatitude(), signInRequest.getUserLongitude());

        // 检查是否在签到范围内（默认50米，可配置）
        double signInRadius = room.getSignInRadius() != null ? room.getSignInRadius() : 50.0;
        return distance <= signInRadius;
    }

    /**
     * 执行签到操作（公共逻辑）
     */
    private Map<String, Object> performSignIn(Integer reservationId, String userId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        User user = userMapper.selectByUuid(userId);

        if (user == null) {
            throw new NotFoundException("用户不存在");
        }

        if (reservation == null || !reservation.getUserId().equals(userId) || !"active".equals(reservation.getStatus())) {
            throw new NotFoundException("未找到有效的预约");
        }

        // 检查时间（预约是否已经开始）
        LocalDateTime now = LocalDateTime.now();
        long delayMinutes = java.time.Duration.between(reservation.getStartTime(), now).toMinutes();

        if (delayMinutes < 0) {
            throw new BusinessException("预约尚未开始，无法签到");
        }

        // 根据延迟时间确定签到状态
        String status = determineSignInStatus(delayMinutes, user);
        // 更新预约状态
        reservationMapper.updateStatus(reservationId, status);
        userMapper.update(user);

        // 清除用户缓存，确保分数等信息及时更新
        cacheService.deleteCache(CACHE_USER_PROFILE_KEY + user.getEmail());
        cacheService.deleteCache(CACHE_RESERVATION_EARLIEST_KEY+user.getUuid());
        // 如果预约完成（正常完成、迟到或缺席），删除对应的锁
        if ("completed".equals(status) || "late".equals(status) || "absent".equals(status)) {
            String date = reservation.getStartTime().toLocalDate().toString();
            int startHour = reservation.getStartTime().getHour();
            int endHour = reservation.getEndTime().getHour();
            cacheService.releaseSeatReservationLock(reservation.getSeatId(), reservation.getUserId(),
                date, startHour, endHour);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("message", "completed".equals(status) ? "签到成功" : "签到已记录");
        result.put("status", status);
        result.put("reservation_id", reservationId);
        return result;
    }

    /**
     * 根据延迟时间确定签到状态并更新用户统计
     */
    private String determineSignInStatus(long delayMinutes, User user) {
        String status;
        if (delayMinutes <= 10) {
            status = "completed";
            user.setAttendTimes((user.getAttendTimes() == null ? 0 : user.getAttendTimes()) + 1);
            user.setScore((user.getScore() == null ? 0f : user.getScore()) + 2);
        } else if (delayMinutes <= 15) {
            status = "late";
            user.setLateTimes((user.getLateTimes() == null ? 0 : user.getLateTimes()) + 1);
            user.setScore(Math.max((user.getScore() == null ? 0f : user.getScore()) - 3, 0));
        } else {
            status = "absent";
            user.setAbsenceTimes((user.getAbsenceTimes() == null ? 0 : user.getAbsenceTimes()) + 1);
            user.setScore(Math.max((user.getScore() == null ? 0f : user.getScore()) - 5, 0));
        }
        return status;
    }

    @Override
    public List<ReservationProfile> getAllReservations() {
        return cacheService.getListWithCache(CACHE_RESERVATIONS_ALL_KEY, CACHE_RESERVATIONS_ALL_TTL,
            () -> {
                List<Reservation> reservations = reservationMapper.selectAll();
                return reservations.stream()
                        .map(this::convertToReservationProfile)
                        .collect(Collectors.toList());
            },
            ReservationProfile.class
        );
    }
    @Override
    @Transactional
    public Map<String, Object> createBulkReservations(ReservationBulkCreate bulkCreate, String userId) {
        List<ReservationBulkCreate.TimeSlot> timeList = bulkCreate.getTimeList();
        List<Map<String, Object>> created = new ArrayList<>();
        List<Map<String, Object>> failed = new ArrayList<>();

        for (ReservationBulkCreate.TimeSlot slot : timeList) {
            String date = slot.getDate();
            String timeRange = slot.getTime();

            if (date == null || timeRange == null) {
                throw new BusinessException("缺少日期或时间段");
            }

            try {
                // 解析时间段 "08:00-09:00"
                String[] times = timeRange.split("-");
                if (times.length != 2) {
                    throw new BusinessException("时间格式错误");
                }
                int startHour = Integer.parseInt(times[0].split(":")[0]);
                int endHour = Integer.parseInt(times[1].split(":")[0]);

                // 创建预约
                ReservationCreate create = new ReservationCreate();
                create.setSeatId(bulkCreate.getSeatId());
                create.setRoomId(bulkCreate.getRoomId());
                create.setDate(date);
                create.setStartHour(startHour);
                create.setEndHour(endHour);

                ReservationProfile profile = createReservation(create, userId);

                Map<String, Object> successItem = new HashMap<>();
                successItem.put("date", date);
                successItem.put("time", timeRange);
                successItem.put("reservationId", profile.getId());
                created.add(successItem);

            } catch (Exception e) {
                Map<String, Object> failItem = new HashMap<>();
                failItem.put("date", date);
                failItem.put("time", timeRange);
                failItem.put("reason", e.getMessage());
                failed.add(failItem);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("created", created);
        result.put("failed", failed);
        return result;
    }

    private LocalDateTime parseDateTime(String date, int hour) {
        return LocalDateTime.parse(date + " " + String.format("%02d:00", hour), 
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private ReservationProfile convertToReservationProfile(Reservation reservation) {
        ReservationProfile profile = new ReservationProfile();
        BeanUtils.copyProperties(reservation, profile);
        
        // 获取座位信息
        Seat seat = seatMapper.selectById(reservation.getSeatId());
        if (seat != null) {
            SeatProfile seatProfile = new SeatProfile();
            seatProfile.setId(seat.getId());
            seatProfile.setCode(seat.getCode());
            seatProfile.setStudyRoomId(seat.getStudyRoomId());
            profile.setSeat(seatProfile);
        }
        
        // 获取用户信息
        User user = userMapper.selectByUuid(reservation.getUserId());
        if (user != null) {
            UserRegisterRes userRes = new UserRegisterRes();
            userRes.setUuid(user.getUuid());
            userRes.setNickName(user.getNickName());
            userRes.setEmail(user.getEmail());
            profile.setUser(userRes);
        }
        
        return profile;
    }

    @Override
    public List<UserReservationStatistics> getUserReservationStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        // 这里需要实现复杂的统计查询
        // 由于涉及复杂的SQL聚合查询，我们需要在Mapper中添加相应的方法
        // 暂时返回空列表，需要在Mapper中实现
        log.info("获取用户预约统计排名，时间范围：{} 到 {}", startDate, endDate);
        // TODO: 实现具体的统计逻辑
        return reservationMapper.getUserReservationStatistics(startDate, endDate);
    }

    @Override
    @Transactional
    public int processTimeoutReservations() {
        // 计算阈值时间（当前时间 - 15分钟）
        LocalDateTime thresholdTime = LocalDateTime.now().minusMinutes(15);

        // 查询超时未到的预约
        List<Reservation> timeoutReservations = reservationMapper.selectTimeoutReservations(thresholdTime);

        if (timeoutReservations == null || timeoutReservations.isEmpty()) {
            return 0;
        }

        int processedCount = 0;
        for (Reservation reservation : timeoutReservations) {
            try {
                String userId = reservation.getUserId();

                // 更新预约状态为 absent
                reservationMapper.updateStatus(reservation.getId(), "absent");

                // 扣除用户信誉分5分，并增加缺席次数
                userMapper.updateScoreAndAbsenceTimes(userId, -5.0f);

                // 清除用户缓存
                User user = userMapper.selectByUuid(userId);
                if (user != null) {
                    cacheService.deleteCache(CACHE_USER_PROFILE_KEY + user.getEmail());
                }

                // 删除预约对应的座位锁
                String date = reservation.getStartTime().toLocalDate().toString();
                int startHour = reservation.getStartTime().getHour();
                int endHour = reservation.getEndTime().getHour();
                cacheService.releaseSeatReservationLock(reservation.getSeatId(), userId,
                    date, startHour, endHour);

                // 清除预约相关缓存
                cacheService.deleteCache(CACHE_RESERVATIONS_ALL_KEY,
                    CACHE_RESERVATIONS_USER_KEY + userId,
                    CACHE_RESERVATION_EARLIEST_KEY + userId);

                log.info("处理超时预约: reservationId={}, userId={}, startTime={}",
                    reservation.getId(), userId, reservation.getStartTime());

                processedCount++;
            } catch (Exception e) {
                log.error("处理超时预约失败: reservationId={}, error={}",
                    reservation.getId(), e.getMessage());
            }
        }

        log.info("定时任务处理超时预约完成，共处理 {} 条", processedCount);
        return processedCount;
    }

    /**
     * 每隔1分钟扫描一次超时未到的预约
     * 如果当前时间超过了预约的 start_time 15分钟，就将预约的状态改为 absent，并扣除用户信誉分
     */
    @Scheduled(fixedRate = 60000)
    public void scheduledProcessTimeoutReservations() {
        log.info("开始执行超时预约处理任务...");
        try {
            processTimeoutReservations();
        } catch (Exception e) { 
            log.error("执行超时预约处理任务失败: {}", e.getMessage(), e);
        }
    }
}

