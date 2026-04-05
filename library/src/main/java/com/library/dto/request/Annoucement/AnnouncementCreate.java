package com.library.dto.request.Annoucement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnnouncementCreate {
    private String title;
    private String content;
    private String ownerId;
}
