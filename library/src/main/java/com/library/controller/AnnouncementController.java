package com.library.controller;

import com.library.dto.reponse.Result;
import com.library.dto.request.Annoucement.AnnouncementCreate;
import com.library.dto.request.Annoucement.AnnouncementDetail;
import com.library.service.AnnouncementService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcements")
@Tag(name = "announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @PostMapping("/create")
    public Result<AnnouncementDetail> createAnnouncement(@RequestBody AnnouncementCreate announcement) {
        return Result.success(announcementService.createAnnouncement(announcement));
    }

    @GetMapping("/getall")
    public Result<List<AnnouncementDetail>> getAllAnnouncements() {
        return Result.success(announcementService.getAllAnnouncements());
    }
}