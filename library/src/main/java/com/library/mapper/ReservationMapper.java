package com.library.mapper;

import com.library.dto.request.Reservation.UserReservationStatistics;
import com.library.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReservationMapper {
    /**
     * 根据座位ID列表和时间范围查询有效预约
     * @param seatIds 座位ID列表
     * @param dayStart 开始时间
     * @param dayEnd 结束时间
     * @return 预约列表
     */
    List<Reservation> selectActiveReservationsBySeatsAndTime(
            @Param("seatIds") List<Integer> seatIds,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd
    );

    /**
     * 根据座位ID和时间范围查询有效预约
     * @param seatId 座位ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 预约列表
     */
    List<Reservation> selectActiveReservationsBySeatAndTime(
            @Param("seatId") Integer seatId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 根据座位ID和日期查询当天有效预约
     * @param seatId 座位ID
     * @param dayStart 当天开始时间
     * @param dayEnd 当天结束时间
     * @return 预约列表
     */
    List<Reservation> selectActiveReservationsBySeatAndDate(
            @Param("seatId") Integer seatId,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd
    );

    /**
     * 根据座位ID和日期查询当天已完成的预约（用于举报功能）
     * @param seatId 座位ID
     * @param dayStart 当天开始时间
     * @param dayEnd 当天结束时间
     * @return 预约列表
     */
    List<Reservation> selectCompletedReservationsBySeatAndDate(
            @Param("seatId") Integer seatId,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd
    );

    /**
     * 插入预约记录
     */
    int insert(Reservation reservation);

    /**
     * 根据ID查询预约
     */
    Reservation selectById(@Param("reservationId") Integer reservationId);

    /**
     * 查询所有预约
     */
    List<Reservation> selectAll();

    /**
     * 根据用户ID查询预约
     */
    List<Reservation> selectByUserId(@Param("userId") String userId);

    /**
     * 根据用户ID和状态查询预约
     */
    List<Reservation> selectByUserIdAndStatus(
            @Param("userId") String userId,
            @Param("status") String status
    );

    /**
     * 根据用户ID查询最早的有效预约
     */
    Reservation selectEarliestActiveByUserId(@Param("userId") String userId);

    /**
     * 更新预约状态
     */
    int updateStatus(@Param("reservationId") Integer reservationId, @Param("status") String status);

    /**
     * 更新预约时间
     */
    int updateTime(
            @Param("reservationId") Integer reservationId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 根据座位ID和时间范围查询是否有冲突的预约
     */
    Reservation selectConflictReservation(
            @Param("seatId") Integer seatId,
            @Param("excludeId") Integer excludeId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 获取用户预约统计排名
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @return 用户预约统计列表
     */
    List<UserReservationStatistics> getUserReservationStatistics(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * 查询超时未到的预约（当前时间超过 start_time 15分钟以上且状态为 active）
     * @param thresholdTime 阈值时间（当前时间 - 15分钟）
     * @return 超时预约列表
     */
    List<Reservation> selectTimeoutReservations(@Param("thresholdTime") LocalDateTime thresholdTime);
}

