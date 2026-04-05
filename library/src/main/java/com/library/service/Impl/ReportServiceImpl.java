package com.library.service.Impl;

import com.library.dto.request.Report.ReportCreate;
import com.library.dto.request.Report.ReportProfile;
import com.library.dto.request.Report.ReportRes;
import com.library.dto.request.ReportImage.ReportImageDetail;
import com.library.dto.request.Seat.SeatProfile;
import com.library.dto.request.User.UserShow;
import com.library.entity.*;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.exception.NoReservationException;
import com.library.mapper.*;
import com.library.service.CacheService;
import com.library.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

import java.time.LocalDateTime;

import static com.library.exception.ErrorCode.NOT_FOUND;
import static com.library.utils.RedisConstants.*;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReportImageMapper reportImageMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private CacheService cacheService;

    @Override
    @Transactional
    public ReportRes createReport(ReportCreate reportCreate, String reporterId) {
        // 查询座位信息
        List<Seat> seats = seatMapper.selectByRoomId(reportCreate.getStudyRoomId());
        Seat seat = seats.stream()
                .filter(s -> s.getCode().equals(reportCreate.getSeatCode()))
                .findFirst()
                .orElse(null);
        
        if (seat == null) {
            throw new NotFoundException("座位不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        
        // 查找当前时间附近是否有人预约此座位（只查询已签到的预约）
        LocalDateTime dayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        List<Reservation> reservations = reservationMapper.selectCompletedReservationsBySeatAndDate(
                seat.getId(), dayStart, dayEnd);
        
        String reportedId = null;
        for (Reservation res : reservations) {
            if (!res.getStartTime().isAfter(now) && !res.getEndTime().isBefore(now)) {
                reportedId = res.getUserId();
                break;
            }
        }

        // 如果没有找到被举报人，抛出异常
        if (reportedId == null) {
            throw new NotFoundException("当前时间段该座位没有预约记录，无法举报");
        }

        // 创建 Report
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setReportedId(reportedId);
        report.setSeatId(seat.getId());
        report.setRoomId(reportCreate.getStudyRoomId());
        report.setDescription(reportCreate.getDescription());
        report.setCreateTime(now);
        report.setStatus("pending");
        
        reportMapper.insert(report);

        // 清除相关缓存
        cacheService.deleteCache(CACHE_REPORTS_ALL_KEY, CACHE_REPORTS_REPORTER_KEY + reporterId, CACHE_REPORTS_REPORTED_KEY + report.getReportedId());

        ReportRes result = new ReportRes();
        BeanUtils.copyProperties(report, result);
        return result;
    }

    @Override
    public List<ReportProfile> getAllReports() {
        return cacheService.getListWithCache(CACHE_REPORTS_ALL_KEY, CACHE_REPORTS_ALL_TTL,
            () -> {
                List<Report> reports = reportMapper.selectAll();
                return convertToReportProfiles(reports);
            },
            ReportProfile.class
        );
    }

    @Override
    public List<ReportProfile> getMyReports(String reporterId) {
        String cacheKey = CACHE_REPORTS_REPORTER_KEY + reporterId;

        return cacheService.getListWithCache(cacheKey, CACHE_REPORT_TTL,
            () -> {
                List<Report> reports = reportMapper.selectByReporterId(reporterId);
                return convertToReportProfiles(reports);
            },
            ReportProfile.class
        );
    }

    @Override
    public List<ReportProfile> getMyReported(String reportedId) {
        String cacheKey = CACHE_REPORTS_REPORTED_KEY + reportedId;

        return cacheService.getListWithCache(cacheKey, CACHE_REPORT_TTL,
            () -> {
                List<Report> reports = reportMapper.selectByReportedId(reportedId);
                return convertToReportProfiles(reports);
            },
            ReportProfile.class
        );
    }

    @Override
    @Transactional
    public ReportRes updateReportStatus(Integer reportId, String status) {
        if (!"pending".equals(status) && !"resolved".equals(status) && !"rejected".equals(status)) {
            throw new BusinessException("无效的状态值");
        }
        
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new NotFoundException("举报不存在");
        }
        
        reportMapper.updateStatus(reportId, status);
        report.setStatus(status);

        // 清除相关缓存
        cacheService.deleteCache(CACHE_REPORTS_ALL_KEY, CACHE_REPORTS_REPORTER_KEY + report.getReporterId(), CACHE_REPORTS_REPORTED_KEY + report.getReportedId());

        ReportRes result = new ReportRes();
        BeanUtils.copyProperties(report, result);
        return result;
    }

    @Override
    public Integer countReportsByReportedId(String reportedId) {
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        return reportMapper.countByReportedIdAndTime(reportedId, threeDaysAgo);
    }

    private List<ReportProfile> convertToReportProfiles(List<Report> reports) {
        return reports.stream().map(report -> {
            ReportProfile profile = new ReportProfile();
            BeanUtils.copyProperties(report, profile);
            
            // 获取举报人信息
            User reporter = userMapper.selectByUuid(report.getReporterId());
            if (reporter != null) {
                UserShow userShow = new UserShow();
                userShow.setUuid(reporter.getUuid());
                userShow.setNickname(reporter.getNickName());
                profile.setReporter(userShow);
            }
            
            // 获取被举报人昵称
            if (report.getReportedId() != null) {
                User reported = userMapper.selectByUuid(report.getReportedId());
                if (reported != null) {
                    profile.setReportedNickname(reported.getNickName());
                }
            }
            
            // 获取座位信息
            Seat seat = seatMapper.selectById(report.getSeatId());
            if (seat != null) {
                SeatProfile seatProfile = new SeatProfile();
                seatProfile.setId(seat.getId());
                seatProfile.setCode(seat.getCode());
                seatProfile.setStudyRoomId(seat.getStudyRoomId());
                profile.setSeat(seatProfile);
            }
            
            // 获取举报图片
            List<ReportImage> images = reportImageMapper.selectByReportId(report.getId());
            List<ReportImageDetail> imageDetails = images.stream().map(image -> {
                ReportImageDetail detail = new ReportImageDetail();
                BeanUtils.copyProperties(image, detail);
                return detail;
            }).collect(Collectors.toList());
            profile.setReportImages(imageDetails);
            
            return profile;
        }).collect(Collectors.toList());
    }
}

