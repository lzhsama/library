package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.SeatBlock.SeatBlockBase;
import com.library.dto.request.SeatBlock.SeatBlockCreate;
import com.library.dto.request.SeatBlock.SeatBlockRes;
import com.library.service.SeatBlockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/blocks")
@Tag(name = "blocks", description = "座位封锁相关接口")
public class SeatBlockController {

    @Autowired
    private SeatBlockService seatBlockService;

    @PostMapping("/create")
    @Operation(summary = "创建座位封锁", description = "创建新的座位封锁记录")
    public Result<SeatBlockBase> createSeatBlock(@RequestBody SeatBlockCreate blockCreate) {
        return Result.success(seatBlockService.createSeatBlock(blockCreate));
    }

    @GetMapping("/getall")
    @Operation(summary = "获取所有封锁记录", description = "获取系统中所有座位封锁记录")
    public Result<List<SeatBlockRes>> getAllBlocks() {
        return Result.success(seatBlockService.getAllBlocks());
    }

    @PostMapping("/update-status/{seatId}/{status}")
    @Operation(summary = "更新封锁状态", description = "根据座位ID更新封锁状态")
    public Result<SeatBlockBase> updateBlockStatus(
            @Parameter(description = "座位ID") @PathVariable Integer seatId,
            @Parameter(description = "状态") @PathVariable String status
    ) {
        return Result.success(seatBlockService.updateBlockStatus(seatId, status));
    }

    @DeleteMapping("/delete/{seatId}")
    @Operation(summary = "删除封锁记录", description = "根据座位ID删除封锁记录")
    public Result<String> deleteBlock(
            @Parameter(description = "座位ID") @PathVariable Integer seatId
    ) {
        seatBlockService.deleteBlock(seatId);
        return Result.success("故障记录已删除");
    }
}











