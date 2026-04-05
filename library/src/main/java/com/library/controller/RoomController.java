package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.Room.RoomDetail;
import com.library.dto.request.Room.RoomShow;
import com.library.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/rooms")
@Tag(name = "Room", description = "房间相关接口")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @GetMapping("/getall")
    @Operation(summary = "获取所有房间", description = "获取系统中所有房间信息")
    public Result<List<RoomDetail>> readAllRooms() {
        return Result.success(roomService.getAllRooms());
    }

    @GetMapping("/get_all_room_seats_status/{date}")
    @Operation(summary = "获取所有房间的座位状态", description = "根据日期获取所有房间及其座位的状态信息")
    public Result<List<RoomShow>> getAllRoomSeatsStatus(
            @Parameter(description = "查询日期") @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return Result.success(roomService.getAllRoomsWithSeatStatusByDay(date));
    }
}


