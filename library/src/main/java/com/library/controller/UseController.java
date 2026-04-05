package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.Usage.UsageByDate;
import com.library.dto.request.Usage.UsageByDateTrend;
import com.library.exception.BusinessException;
import com.library.service.UseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/use")
@Tag(name = "use", description = "使用统计相关接口")
public class UseController {

    @Autowired
    private UseService useService;

    @GetMapping("/by_date/{date}")
    @Operation(summary = "按日期获取房间使用情况汇总", description = "根据指定日期获取所有房间的使用情况统计")
    public Result<List<UsageByDate>> getUsageByDate(
            @Parameter(description = "查询日期，格式：yyyy-MM-dd", example = "2024-01-15")
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date
    ) {
        // 验证日期参数
        if (date == null) {
            throw new BusinessException("日期参数不能为空");
        }

        // 防止查询过远的日期（例如超过1年的数据）
        LocalDate oneYearAgo = LocalDate.now().minusYears(1);
        if (date.isBefore(oneYearAgo)) {
            throw new BusinessException("查询日期不能早于一年前");
        }
        log.info("查询日期 {} 的房间使用情况", date);
        List<UsageByDate> result = useService.getUsageByDate(date);

        if (result == null || result.isEmpty()) {
            log.warn("日期 {} 没有找到使用数据", date);
            return Result.success(new ArrayList<>()); // 返回空列表而不是null
        }

        log.info("成功返回 {} 个房间的使用数据", result.size());
        return Result.success(result);
    }

    @GetMapping("/trend/by_date/{days}/{roomName}")
    @Operation(summary = "获取房间使用率趋势", description = "根据天数和房间名获取指定房间的使用率趋势数据")
    public Result<List<UsageByDateTrend>> getRoomUsageRatesTrend(
            @Parameter(description = "天数") @PathVariable Integer days,
            @Parameter(description = "房间名称") @PathVariable String roomName
    ) {
        return Result.success(useService.getRoomUsageRatesTrend(roomName, days));
    }

    @GetMapping("/slots/{days}")
    @Operation(summary = "获取所有房间时间段使用情况", description = "获取指定天数内所有房间各时间段的使用情况统计")
    public Result<Map<String, Map<String, Integer>>> getAllRoomsTimeSlotUsage(
            @Parameter(description = "天数") @PathVariable Integer days
    ) {
        return Result.success(useService.getAllRoomTimeSlotUsagesForDays(days));
    }
}
