package com.library.mapper;

import com.library.entity.Reservation;
import com.library.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UseMapper {

    /**
     * 查询所有活跃的房间
     * @return 房间列表
     */
    List<Room> selectActiveRooms();

    /**
     * 根据房间ID查询当天预约数量
     * @param roomId 房间ID
     * @param dayStart 当天开始时间
     * @param dayEnd 当天结束时间
     * @param validStatuses 有效的状态列表
     * @return 预约数量
     */
    Integer countReservationsByRoomAndDate(
            @Param("roomId") Integer roomId,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd,
            @Param("validStatuses") List<String> validStatuses
    );

    /**
     * 查询指定时间范围内的所有有效预约
     * @param startDate 开始日期时间
     * @param endDate 结束日期时间
     * @param validStatuses 有效的状态列表
     * @return 预约列表
     */
    List<Reservation> selectReservationsInDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("validStatuses") List<String> validStatuses
    );
}
