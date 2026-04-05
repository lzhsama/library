package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.Reservation.*;
import com.library.entity.User;
import com.library.exception.NotFoundException;
import com.library.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/reservations")
@Tag(name = "reservations", description = "预约相关接口")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping("/create/")
    @Operation(summary = "创建预约", description = "创建新的座位预约")
    public Result<ReservationProfile> createReservation(@RequestBody ReservationCreate reservationCreate) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = currentUser.getUuid();
        return Result.success(reservationService.createReservation(reservationCreate, userId));
    }

    @GetMapping("/me")
    @Operation(summary = "获取我的预约", description = "获取当前用户的所有预约")
    public Result<List<ReservationProfile>> getUserReservations() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = currentUser.getUuid();
        return Result.success(reservationService.getUserReservations(userId));
    }

    @PostMapping("/update-status/{reservationId}/{status}")
    @Operation(summary = "更新预约状态", description = "根据预约ID更新预约状态")
    public Result<ReservationProfile> updateReservationStatus(
            @Parameter(description = "预约ID") @PathVariable Integer reservationId,
            @Parameter(description = "状态") @PathVariable String status
    ) {
        return Result.success(reservationService.updateReservationStatus(reservationId, status));
    }

    @GetMapping("/earliest")
    @Operation(summary = "获取最早的有效预约", description = "获取当前用户最早的有效预约")
    public Result<ReservationProfile> getEarliestActiveReservation() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = currentUser.getUuid();
        ReservationProfile profile = reservationService.getEarliestActiveReservation(userId);
        if (profile == null) {
            throw new NotFoundException("没有有效的预约");
        }
        return Result.success(profile);
    }

    @PostMapping("/update-time/")
    @Operation(summary = "更新预约时间", description = "根据预约ID更新预约时间")
    public Result<ReservationProfile> updateReservationTime(@RequestBody ReservationTimeUpdate timeUpdate) {
        return Result.success(reservationService.updateReservationTime(timeUpdate.getId(), timeUpdate));
    }

    @PostMapping("/sign-in/{reservationId}")
    @Operation(summary = "签到预约", description = "对指定预约进行签到，需要提供GPS位置")
    public Result<Map<String, Object>> signInReservation(
            @Parameter(description = "预约ID") @PathVariable Integer reservationId,
            @RequestBody ReservationSignIn signInRequest
    ) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = currentUser.getUuid();
        return Result.success(reservationService.signInReservation(reservationId, userId, signInRequest));
    }

    @PostMapping("/sign-in-simple/{reservationId}")
    @Operation(summary = "简单签到预约", description = "对指定预约进行简单签到，不需要GPS位置")
    public Result<Map<String, Object>> signInReservationSimple(
            @Parameter(description = "预约ID") @PathVariable Integer reservationId
    ) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String userId = currentUser.getUuid();
        return Result.success(reservationService.signInReservationSimple(reservationId, userId));
    }

    @GetMapping("/getall")
    @Operation(summary = "获取所有预约", description = "获取系统中所有预约记录")
    public Result<List<ReservationProfile>> getAllReservations() {
        return Result.success(reservationService.getAllReservations());
    }

    @PostMapping("/bulk-create/")
    @Operation(summary = "批量创建预约", description = "为一个座位在多个时间段创建预约")
    public Result<Map<String, Object>> bulkCreateReservations(@RequestBody ReservationBulkCreate bulkCreate) {
        try {
            User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String userId = currentUser.getUuid();
            return Result.success(reservationService.createBulkReservations(bulkCreate, userId));
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/ranking/by-date")
    @Operation(summary = "用户预约统计排名", description = "根据时间范围获取用户的预约统计排名")
    public Result<List<UserReservationStatistics>> getUserReservationStatistics(
            @Parameter(description = "开始时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @Parameter(description = "结束时间") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate
    ) {
        return Result.success(reservationService.getUserReservationStatistics(startDate, endDate));
    }

}

