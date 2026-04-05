package com.library.service.Impl;

import com.library.dto.request.Usage.UsageByDate;
import com.library.dto.request.Usage.UsageByDateTrend;
import com.library.entity.Reservation;
import com.library.entity.Room;
import com.library.exception.NotFoundException;
import com.library.mapper.UseMapper;
import com.library.service.UseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UseServiceImpl implements UseService {

    @Autowired
    private UseMapper useMapper;

    private static final List<String> VALID_STATUSES = Arrays.asList("active", "completed", "late","absent");
    private static final int START_HOUR = 8;
    private static final int END_HOUR = 20;

    @Override
    public List<UsageByDate> getUsageByDate(LocalDate targetDate) {
        log.info("开始查询日期 {} 的房间使用情况", targetDate);

        try {
            // 查询所有启用的房间
            List<Room> rooms = useMapper.selectActiveRooms();
            log.debug("找到 {} 个活跃房间", rooms.size());

            if (rooms.isEmpty()) {
                throw new NotFoundException("没有找到活跃的房间");
            }

            // 计算当天的时间范围
            LocalDateTime dayStart = targetDate.atStartOfDay();
            LocalDateTime dayEnd = targetDate.atTime(LocalTime.MAX);
            log.debug("查询时间范围: {} 到 {}", dayStart, dayEnd);

            // 组装返回数据
            List<UsageByDate> result = new ArrayList<>();
            for (Room room : rooms) {
                try {
                    Integer reservedSlots = useMapper.countReservationsByRoomAndDate(
                            room.getId(), dayStart, dayEnd, VALID_STATUSES
                    );

                    if (reservedSlots == null) {
                        reservedSlots = 0;
                    }

                    // 验证房间容量
                    Integer totalSlots = room.getCapacity();
                    if (totalSlots == null || totalSlots <= 0) {
                        log.warn("房间 {} 的容量无效: {}", room.getName(), totalSlots);
                        totalSlots = 0;
                    }

                    UsageByDate usage = new UsageByDate();
                    usage.setRoomId(room.getId());
                    usage.setRoomName(room.getName() != null ? room.getName() : "未知房间");
                    usage.setReservedSlots(reservedSlots);
                    usage.setTotalSlots(totalSlots);
                    result.add(usage);

                    log.debug("房间 {}: 已预约 {} / 总容量 {}", room.getName(), reservedSlots, totalSlots);

                } catch (Exception e) {
                    log.error("处理房间 {} 数据时出错: {}", room.getName(), e.getMessage(), e);
                    // 继续处理其他房间
                }
            }

            log.info("成功生成 {} 个房间的使用情况数据", result.size());
            return result;

        } catch (Exception e) {
            log.error("查询日期 {} 的房间使用情况时发生错误: {}", targetDate, e.getMessage(), e);
            throw new RuntimeException("查询使用情况失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<UsageByDateTrend> getRoomUsageRatesTrend(String roomName, Integer days) {
        // 获取指定房间
        List<Room> rooms = useMapper.selectActiveRooms();
        Room room = rooms.stream()
                .filter(r -> r.getName().equals(roomName))
                .findFirst()
                .orElse(null);

        if (room == null) {
            throw new NotFoundException("没有找到指定房间");
        }

        LocalDate today = LocalDate.now();
        List<UsageByDateTrend> results = new ArrayList<>();

        for (int i = 0; i < days; i++) {
            LocalDate targetDate = today.minusDays(i);
            LocalDateTime dayStart = targetDate.atStartOfDay();
            LocalDateTime dayEnd = targetDate.atTime(LocalTime.MAX);

            // 查询该房间在该日期的预约数量
            Integer reservedCount = useMapper.countReservationsByRoomAndDate(
                    room.getId(), dayStart, dayEnd, VALID_STATUSES
            );
            if (reservedCount == null) {
                reservedCount = 0;
            }

            // 计算当天总预约容量（按小时预约，乘以小时数）
            int totalSlots = room.getCapacity() * 24; // 假设每天 24 小时开放

            double usageRate = (totalSlots > 0) ? (reservedCount.doubleValue() / totalSlots * 100) : 0.0;
            usageRate = Math.round(usageRate * 10.0) / 10.0; // 保留一位小数

            UsageByDateTrend trend = new UsageByDateTrend();
            trend.setDate(targetDate);
            trend.setRate(usageRate);
            results.add(trend);
        }

        // 按日期升序返回（最近日期在后面）
        return results.stream()
                .sorted(Comparator.comparing(UsageByDateTrend::getDate))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Map<String, Integer>> getAllRoomTimeSlotUsagesForDays(Integer days) {
        LocalDate today = LocalDate.now();

        // 初始化结构
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();
        for (int h = START_HOUR; h < END_HOUR; h++) {
            String slotLabel = String.format("%02d:00-%02d:00", h, h + 1);
            result.put(slotLabel, new HashMap<>());
        }

        // 获取所有活跃房间
        List<Room> rooms = useMapper.selectActiveRooms();
        if (rooms.isEmpty()) {
            throw new NotFoundException("没有找到可用房间");
        }

        Map<Integer, String> roomIdToName = rooms.stream()
                .collect(Collectors.toMap(Room::getId, Room::getName));

        // 日期范围
        LocalDateTime startDate = today.minusDays(days - 1).atStartOfDay();
        LocalDateTime endDate = today.atTime(LocalTime.MAX);

        // 查询所有预约
        List<Reservation> reservations = useMapper.selectReservationsInDateRange(
                startDate, endDate, VALID_STATUSES
        );

        for (Reservation res : reservations) {
            if (!roomIdToName.containsKey(res.getRoomId())) {
                continue;
            }

            int hour = res.getStartTime().getHour();
            if (START_HOUR <= hour && hour < END_HOUR) {
                String slotLabel = String.format("%02d:00-%02d:00", hour, hour + 1);
                String roomName = roomIdToName.get(res.getRoomId());
                Map<String, Integer> slotData = result.get(slotLabel);
                slotData.put(roomName, slotData.getOrDefault(roomName, 0) + 1);
            }
        }

        return result;
    }
}
