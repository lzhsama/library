package com.library.service;

import com.library.dto.request.Annoucement.AnnouncementCreate;
import com.library.dto.request.Annoucement.AnnouncementDetail;
import com.library.entity.Announcement;

import java.util.List;

public interface AnnouncementService {
    public AnnouncementDetail createAnnouncement(AnnouncementCreate announcementIn);

    List<AnnouncementDetail> getAllAnnouncements();
}
