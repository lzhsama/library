package com.library.dto.request.Annoucement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnnouncementDetail {
    private int id;
    private String title;
    private String content;
    private String ownerId;
    private LocalDateTime createTime;
}
