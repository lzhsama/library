package com.library.service;

import com.library.dto.request.Seat.SeatBase;
import com.library.dto.request.Seat.SeatCreate;
import com.library.dto.request.Seat.SeatDetail;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 座位服务接口
 */
public interface SeatService {
    /**
     * 获取座位可用性
     * @param roomId 房间ID（可选）
     * @param date 日期（可选）
     * @param startHour 开始小时（可选）
     * @param endHour 结束小时（可选）
     * @return 座位详情列表
     */
    List<SeatDetail> getSeatAvailability(Integer roomId, LocalDate date, Integer startHour, Integer endHour);

    /**
     * 获取所有座位
     * @return 座位列表
     */
    List<SeatBase> getAllSeats();

    /**
     * 创建座位
     * @param seatCreate 座位创建DTO
     * @return 座位基础信息
     */
    SeatBase createSeat(SeatCreate seatCreate);

    /**
     * 删除座位
     * @param seatId 座位ID
     */
    void deleteSeat(Integer seatId);

    /**
     * 根据日期获取座位状态
     * @param seatId 座位ID
     * @param date 日期字符串（格式：yyyy-MM-dd）
     * @return 状态列表
     */
    List<Map<String, Object>> getSeatStatusByDate(Integer seatId, String date);

    /**
     * 根据ID获取座位
     * @param seatId 座位ID
     * @return 座位基础信息
     */
    SeatBase getSeatById(Integer seatId);
}


