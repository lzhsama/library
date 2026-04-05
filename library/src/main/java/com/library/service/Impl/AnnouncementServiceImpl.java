package com.library.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.library.dto.request.Annoucement.AnnouncementCreate;
import com.library.dto.request.Annoucement.AnnouncementDetail;
import com.library.exception.NotFoundException;
import com.library.mapper.AnnouncementMapper;
import com.library.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.library.entity.Announcement;

import java.time.LocalDateTime;
import java.util.List;

import static com.library.exception.ErrorCode.NOT_FOUND;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {
    @Autowired
    private AnnouncementMapper announcementMapper;

    public AnnouncementDetail createAnnouncement(AnnouncementCreate announcementCreate) {
        // 校验 owner_id 是否存在
        if (!announcementMapper.checkUserExists(announcementCreate.getOwnerId())) {
            throw new NotFoundException("用户不存在！");
        }

        // 创建 Announcement 实例
        Announcement announcement = new Announcement();
        announcement.setOwnerId(announcementCreate.getOwnerId());
        announcement.setTitle(announcementCreate.getTitle());
        announcement.setContent(announcementCreate.getContent());
        announcement.setCreateTime(LocalDateTime.now());
        announcementMapper.insert(announcement);
        AnnouncementDetail announcementDetail = new AnnouncementDetail();
        BeanUtil.copyProperties(announcement,announcementDetail);
        return announcementDetail;
    }

    public List<AnnouncementDetail> getAllAnnouncements() {
        return announcementMapper.findAllOrderByCreateTimeDesc();
    }
}
