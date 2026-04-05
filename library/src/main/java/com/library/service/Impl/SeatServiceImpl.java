package com.library.service.Impl;

import com.library.dto.request.Seat.SeatBase;
import com.library.dto.request.Seat.SeatCreate;
import com.library.dto.request.Seat.SeatDetail;
import com.library.entity.Reservation;
import com.library.entity.Seat;
import com.library.entity.SeatBlock;
import com.library.entity.User;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.mapper.*;
import com.library.service.CacheService;
import com.library.service.SeatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

import java.time.LocalDate;
import static com.library.utils.RedisConstants.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SeatServiceImpl implements SeatService {

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatBlockMapper seatBlockMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CacheService cacheService;

    @Override
    public List<SeatDetail> getSeatAvailability(Integer roomId, LocalDate date, Integer startHour, Integer endHour) {
        // Step 1: 获取所有座位（可按房间筛选）
        List<Seat> seats;
        if (roomId != null) {
            seats = seatMapper.selectByRoomId(roomId);
        } else {
            seats = seatMapper.selectAll();
        }

        if (seats.isEmpty()) {
            return new ArrayList<>();
        }

        List<Integer> seatIds = seats.stream().map(Seat::getId).collect(Collectors.toList());

        // Step 2: 构建起止时间
        Map<Integer, String> blockedMap;
        Set<Integer> reservedIds;
        
        if (date != null && startHour != null && endHour != null) {
            LocalDateTime startTime = LocalDateTime.of(date, LocalTime.of(startHour, 0));
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.of(endHour, 0));

            // Step 3: 查询所有在当前时间段"之前"创建、且仍处于 active 状态的禁用记录
            List<SeatBlock> blocks = seatBlockMapper.selectActiveBlocksBySeatsAndTime(seatIds, endTime);
            blockedMap = blocks.stream()
                    .collect(Collectors.toMap(SeatBlock::getSeatId, SeatBlock::getReason, (v1, v2) -> v1));

            // Step 4: 获取有时间重叠的预约记录
            List<Reservation> reservations = reservationMapper.selectActiveReservationsBySeatsAndTime(
                    seatIds, startTime, endTime);
            reservedIds = reservations.stream()
                    .map(Reservation::getSeatId)
                    .collect(Collectors.toSet());
        } else {
            blockedMap = new HashMap<>();
            reservedIds = new HashSet<>();
        }

        // Step 5: 构建返回结构
        final Map<Integer, String> finalBlockedMap = blockedMap;
        final Set<Integer> finalReservedIds = reservedIds;
        return seats.stream().map(seat -> {
            SeatDetail detail = new SeatDetail();
            detail.setId(seat.getId());
            detail.setCode(seat.getCode());
            detail.setStudyRoomId(seat.getStudyRoomId());
            
            if (finalBlockedMap.containsKey(seat.getId())) {
                detail.setStatus("disabled");
                detail.setDisabledReason(finalBlockedMap.get(seat.getId()));
            } else if (finalReservedIds.contains(seat.getId())) {
                detail.setStatus("reserved");
                detail.setDisabledReason(null);
            } else {
                detail.setStatus("available");
                detail.setDisabledReason(null);
            }
            
            return detail;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SeatBase> getAllSeats() {
        return cacheService.getListWithCache(CACHE_SEATS_ALL_KEY, CACHE_SEAT_TTL,
            () -> {
                List<Seat> seats = seatMapper.selectAll();
                return seats.stream().map(seat -> {
                    SeatBase base = new SeatBase();
                    BeanUtils.copyProperties(seat, base);
                    return base;
                }).collect(Collectors.toList());
            },
            SeatBase.class
        );
    }

    @Override
    @Transactional
    public SeatBase createSeat(SeatCreate seatCreate) {
        // Step 1: 检查房间是否存在
        com.library.entity.Room room = roomMapper.selectById(seatCreate.getStudyRoomId());
        if (room == null) {
            throw new NotFoundException("指定的房间不存在");
        }

        // Step 2: 创建座位
        Seat seat = new Seat();
        seat.setCode(seatCreate.getCode());
        seat.setDescription(seatCreate.getDescription());
        seat.setStudyRoomId(seatCreate.getStudyRoomId());
        seatMapper.insert(seat);

        // 清除所有座位列表缓存
        cacheService.deleteCache(CACHE_SEATS_ALL_KEY);

        SeatBase result = new SeatBase();
        BeanUtils.copyProperties(seat, result);
        return result;
    }

    @Override
    @Transactional
    public void deleteSeat(Integer seatId) {
        Seat seat = seatMapper.selectById(seatId);
        if (seat == null) {
            throw new NotFoundException("该座位不存在");
        }

        // 可以添加逻辑，防止删除已预约的座位（可选）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minTime = LocalDateTime.of(1000, 1, 1, 0, 0, 0);
        List<Reservation> activeReservations = reservationMapper.selectActiveReservationsBySeatAndTime(
                seatId, minTime, now);
        if (!activeReservations.isEmpty()) {
            throw new BusinessException("该座位仍有未完成的预约，无法删除");
        }

        seatMapper.deleteById(seatId);

        // 清除相关缓存
        cacheService.deleteCache(CACHE_SEATS_ALL_KEY, CACHE_SEAT_KEY + seatId);
    }

    @Override
    public List<Map<String, Object>> getSeatStatusByDate(Integer seatId, String date) {
        List<Map<String, Object>> statusList = new ArrayList<>();
        LocalDate baseDate = LocalDate.parse(date);
        LocalDateTime dayStart = baseDate.atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);

        // 查询当天有效预约记录
        List<Reservation> reservations = reservationMapper.selectActiveReservationsBySeatAndDate(
                seatId, dayStart, dayEnd);

        // 查询该座位的所有 active SeatBlock，用于屏蔽时段
        List<SeatBlock> seatBlocks = seatBlockMapper.selectActiveBlocksBySeatId(seatId);

        for (int hour = 8; hour < 20; hour++) {
            LocalDateTime slotStart = baseDate.atTime(hour, 0);
            LocalDateTime slotEnd = slotStart.plusHours(1);
            String timeStr = String.format("%02d:00-%02d:00", hour, hour + 1);

            String status = "available";
            Map<String, Object> slotInfo = new HashMap<>();
            slotInfo.put("time", timeStr);
            slotInfo.put("status", status);

            // 判断是否被禁用（create_time < slotStart 且 status='active'）
            for (SeatBlock block : seatBlocks) {
                if (block.getCreateTime().isBefore(slotStart)) {
                    status = "disabled";
                    slotInfo.put("status", status);
                    break;
                }
            }

            // 如果未被禁用，检查是否被预约
            if ("available".equals(status)) {
                for (Reservation res : reservations) {
                    if (res.getStartTime().equals(slotStart) && res.getEndTime().equals(slotEnd)) {
                        status = "booked";
                        slotInfo.put("status", status);
                        slotInfo.put("user_id", res.getUserId());
                        // 查询用户信息
                        User user = userMapper.selectByUuid(res.getUserId());
                        if (user != null) {
                            slotInfo.put("user_nickname", user.getNickName());
                            slotInfo.put("user_email", user.getEmail());
                        }
                        break;
                    }
                }
            }

            statusList.add(slotInfo);
        }

        return statusList;
    }

    @Override
    public SeatBase getSeatById(Integer seatId) {
        String cacheKey = CACHE_SEAT_KEY + seatId;

        return cacheService.getWithCache(cacheKey, CACHE_SEAT_TTL,
            () -> {
                Seat seat = seatMapper.selectById(seatId);
                if (seat == null) {
                    throw new NotFoundException("座位不存在");
                }
                SeatBase result = new SeatBase();
                BeanUtils.copyProperties(seat, result);
                return result;
            },
            SeatBase.class
        );
    }
}

