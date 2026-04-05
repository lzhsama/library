package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.Report.ReportCreate;
import com.library.dto.request.Report.ReportProfile;
import com.library.dto.request.Report.ReportRes;
import com.library.entity.User;
import com.library.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/reports")
@Tag(name = "reports", description = "举报相关接口")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/create")
    @Operation(summary = "创建举报", description = "创建新的举报记录")
    public Result<ReportRes> createReport(@RequestBody ReportCreate reportCreate) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String reporterId = currentUser.getUuid();
        return Result.success(reportService.createReport(reportCreate, reporterId));
    }

    @GetMapping("/getall")
    @Operation(summary = "获取所有举报", description = "获取系统中所有举报记录")
    public Result<List<ReportProfile>> getAllReports() {
        return Result.success(reportService.getAllReports());
    }

    @GetMapping("/mine")
    @Operation(summary = "获取我的举报", description = "获取当前用户创建的举报记录")
    public Result<List<ReportProfile>> getMyReports() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String reporterId = currentUser.getUuid();
        return Result.success(reportService.getMyReports(reporterId));
    }

    @GetMapping("/reported/mine")
    @Operation(summary = "获取我被举报的记录", description = "获取当前用户被举报的记录")
    public Result<List<ReportProfile>> getMyReported() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String reportedId = currentUser.getUuid();
        return Result.success(reportService.getMyReported(reportedId));
    }

    @PostMapping("/update-status/{reportId}/{status}")
    @Operation(summary = "更新举报状态", description = "根据举报ID更新举报状态")
    public Result<ReportRes> updateReportStatus(
            @Parameter(description = "举报ID") @PathVariable Integer reportId,
            @Parameter(description = "状态") @PathVariable String status
    ) {
        return Result.success(reportService.updateReportStatus(reportId, status));
    }

    @GetMapping("/count-reported/")
    @Operation(summary = "统计被举报次数", description = "统计当前用户最近3天被举报的次数")
    public Result<Map<String, Object>> getReportCount() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String reportedId = currentUser.getUuid();
        Integer count = reportService.countReportsByReportedId(reportedId);
        Map<String, Object> result = new HashMap<>();
        result.put("reported_id", reportedId);
        result.put("report_count", count);
        return Result.success(result);
    }
}











