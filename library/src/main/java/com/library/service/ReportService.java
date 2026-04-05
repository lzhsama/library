package com.library.service;

import com.library.dto.request.Report.ReportCreate;
import com.library.dto.request.Report.ReportProfile;
import com.library.dto.request.Report.ReportRes;

import java.util.List;

public interface ReportService {
    /**
     * 创建举报
     */
    ReportRes createReport(ReportCreate reportCreate, String reporterId);

    /**
     * 获取所有举报
     */
    List<ReportProfile> getAllReports();

    /**
     * 获取我的举报（我举报别人的）
     */
    List<ReportProfile> getMyReports(String reporterId);

    /**
     * 获取我被举报的记录（我被别人举报的）
     */
    List<ReportProfile> getMyReported(String reportedId);

    /**
     * 更新举报状态
     */
    ReportRes updateReportStatus(Integer reportId, String status);

    /**
     * 统计被举报次数（最近3天）
     */
    Integer countReportsByReportedId(String reportedId);
}











