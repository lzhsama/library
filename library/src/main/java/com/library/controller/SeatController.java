package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.Seat.SeatBase;
import com.library.dto.request.Seat.SeatCreate;
import com.library.dto.request.Seat.SeatDetail;
import com.library.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/seats")
@Tag(name = "seats", description = "座位相关接口")
public class SeatController {

    @Autowired
    private SeatService seatService;

    @GetMapping("/availability")
    @Operation(summary = "查询座位可用性", description = "根据房间ID、日期和时间范围查询座位可用性")
    public Result<List<SeatDetail>> checkAvailability(
            @Parameter(description = "房间ID") @RequestParam(required = false) Integer roomId,
            @Parameter(description = "日期") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "开始小时") @RequestParam(required = false) Integer startHour,
            @Parameter(description = "结束小时") @RequestParam(required = false) Integer endHour
    ) {
        List<SeatDetail> availability = seatService.getSeatAvailability(roomId, date, startHour, endHour);
        return Result.success(availability);
    }

    @GetMapping("/getall")
    @Operation(summary = "获取所有座位", description = "获取系统中所有座位信息")
    public Result<List<SeatBase>> getAllSeats() {
        return Result.success(seatService.getAllSeats());
    }

    @PostMapping("/create")
    @Operation(summary = "创建座位", description = "创建新的座位")
    public Result<SeatBase> createSeat(@RequestBody SeatCreate seat) {
        return Result.success(seatService.createSeat(seat));
    }

    @DeleteMapping("/delete/{seatId}")
    @Operation(summary = "删除座位", description = "根据座位ID删除座位")
    public Result<String> deleteSeat(
            @Parameter(description = "座位ID") @PathVariable Integer seatId
    ) {
        seatService.deleteSeat(seatId);
        return Result.success("座位已成功删除");
    }

    @GetMapping("/{seatId}/{date}/status")
    @Operation(summary = "获取座位状态", description = "根据座位ID和日期获取座位的详细状态信息")
    public Result<List<Map<String, Object>>> getSeatStatus(
            @Parameter(description = "座位ID") @PathVariable Integer seatId,
            @Parameter(description = "日期，格式：yyyy-MM-dd") @PathVariable String date
    ) {
        return Result.success(seatService.getSeatStatusByDate(seatId, date));
    }

    @GetMapping("/{seatId}")
    @Operation(summary = "根据ID获取座位", description = "根据座位ID获取座位详细信息")
    public Result<SeatBase> getSeatById(
            @Parameter(description = "座位ID") @PathVariable Integer seatId
    ) {
        return Result.success(seatService.getSeatById(seatId));
    }
}


