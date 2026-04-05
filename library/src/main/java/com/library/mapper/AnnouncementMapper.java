package com.library.mapper;

import java.util.List;

import com.library.dto.request.Annoucement.AnnouncementDetail;
import com.library.entity.Announcement;
import org.apache.ibatis.annotations.Param;

public interface AnnouncementMapper {
    // 创建公告
    int insert(Announcement announcement);

    // 获取所有公告（按创建时间倒序）
    List<AnnouncementDetail> findAllOrderByCreateTimeDesc();

    // 根据ID查询用户是否存在
    boolean checkUserExists(@Param("userId") String userId);
}
