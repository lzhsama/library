package com.library.service;

import com.library.dto.request.Usage.UsageByDate;
import com.library.dto.request.Usage.UsageByDateTrend;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 使用统计服务接口
 */
public interface UseService {

    /**
     * 根据日期获取房间使用情况汇总
     * @param date 查询日期
     * @return 房间使用情况列表
     */
    List<UsageByDate> getUsageByDate(LocalDate date);

    /**
     * 获取房间使用率趋势
     * @param roomName 房间名称
     * @param days 天数
     * @return 使用率趋势列表
     */
    List<UsageByDateTrend> getRoomUsageRatesTrend(String roomName, Integer days);

    /**
     * 获取所有房间指定天数的时间段使用情况
     * @param days 天数
     * @return 时间段使用情况映射
     */
    Map<String, Map<String, Integer>> getAllRoomTimeSlotUsagesForDays(Integer days);
}
