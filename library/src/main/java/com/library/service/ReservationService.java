package com.library.service;

import com.library.dto.request.Reservation.ReservationBulkCreate;
import com.library.dto.request.Reservation.ReservationCreate;
import com.library.dto.request.Reservation.ReservationProfile;
import com.library.dto.request.Reservation.ReservationSignIn;
import com.library.dto.request.Reservation.ReservationTimeUpdate;
import com.library.dto.request.Reservation.UserReservationStatistics;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ReservationService {
    /**
     * 创建预约
     */
    ReservationProfile createReservation(ReservationCreate reservationCreate, String userId);

    /**
     * 批量创建预约
     */
    Map<String, Object> createBulkReservations(ReservationBulkCreate bulkCreate, String userId);

    /**
     * 获取当前用户的所有预约
     */
    List<ReservationProfile> getUserReservations(String userId);

    /**
     * 更新预约状态
     */
    ReservationProfile updateReservationStatus(Integer reservationId, String status);

    /**
     * 获取最早的有效预约
     */
    ReservationProfile getEarliestActiveReservation(String userId);

    /**
     * 更新预约时间
     */
    ReservationProfile updateReservationTime(Integer reservationId, ReservationTimeUpdate timeUpdate);

    /**
     * 签到预约
     */
    Map<String, Object> signInReservation(Integer reservationId, String userId, ReservationSignIn signInRequest);

    /**
     * 简单签到预约（不需要GPS位置）
     */
    Map<String, Object> signInReservationSimple(Integer reservationId, String userId);

    /**
     * 获取所有预约
     */
    List<ReservationProfile> getAllReservations();

    /**
     * 获取用户预约统计排名
     */
    List<UserReservationStatistics> getUserReservationStatistics(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 处理超时未到的预约（定时任务调用）
     * 将超过预约开始时间15分钟且未签到的预约状态改为 absent，并扣除用户信誉分
     * @return 处理的数量
     */
    int processTimeoutReservations();
}











