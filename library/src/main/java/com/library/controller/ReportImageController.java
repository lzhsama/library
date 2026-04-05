package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.ReportImage.ReportImageCreate;
import com.library.dto.request.ReportImage.ReportImageDetail;
import com.library.entity.User;
import com.library.service.ReportImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/report_images")
@Tag(name = "report_images", description = "举报图片相关接口")
public class ReportImageController {

    @Autowired
    private ReportImageService reportImageService;

    @PostMapping(value = "/uploadimage/{reportId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传举报图片", description = "为指定举报上传图片")
    public Result<ReportImageDetail> uploadImage(
            @Parameter(description = "举报ID") @PathVariable Integer reportId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String reporterId = currentUser.getUuid();
        ReportImageDetail reportImageDetail = reportImageService.uploadImage(file, reporterId, reportId);
        return Result.success(reportImageDetail);
    }

    @GetMapping("/{reportId}")
    @Operation(summary = "获取举报图片", description = "根据举报ID获取所有图片")
    public Result<List<ReportImageDetail>> getImagesByReportId(
            @Parameter(description = "举报ID") @PathVariable Integer reportId
    ) {
        return Result.success(reportImageService.getImagesByReportId(reportId));
    }

    @DeleteMapping("/delete/{imageId}")
    @Operation(summary = "删除图片", description = "根据图片ID删除图片")
    public Result<String> deleteImageById(
            @Parameter(description = "图片ID") @PathVariable Integer imageId
    ) {
        reportImageService.deleteImageById(imageId);
        return Result.success("图片已删除");
    }
}











