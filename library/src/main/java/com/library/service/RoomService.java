package com.library.service;

import com.library.dto.request.Room.RoomDetail;
import com.library.dto.request.Room.RoomShow;

import java.time.LocalDate;
import java.util.List;

/**
 * 房间服务接口
 */
public interface RoomService {
    /**
     * 获取所有房间
     * @return 房间详情列表
     */
    List<RoomDetail> getAllRooms();

    /**
     * 根据日期获取所有房间的座位状态
     * @param date 查询日期
     * @return 房间展示列表
     */
    List<RoomShow> getAllRoomsWithSeatStatusByDay(LocalDate date);
}


