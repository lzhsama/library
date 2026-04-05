package com.library.mapper;

import com.library.entity.Report;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReportMapper {
    /**
     * 插入举报记录
     */
    int insert(Report report);

    /**
     * 根据ID查询举报
     */
    Report selectById(@Param("reportId") Integer reportId);

    /**
     * 查询所有举报
     */
    List<Report> selectAll();

    /**
     * 根据举报人ID查询举报
     */
    List<Report> selectByReporterId(@Param("reporterId") String reporterId);

    /**
     * 根据被举报人ID查询举报
     */
    List<Report> selectByReportedId(@Param("reportedId") String reportedId);

    /**
     * 更新举报状态
     */
    int updateStatus(@Param("reportId") Integer reportId, @Param("status") String status);

    /**
     * 根据被举报人ID和时间范围统计举报数量
     */
    int countByReportedIdAndTime(
            @Param("reportedId") String reportedId,
            @Param("startTime") LocalDateTime startTime
    );
}


