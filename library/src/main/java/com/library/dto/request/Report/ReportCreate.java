package com.library.dto.request.Report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportCreate {
    private int studyRoomId;
    private String seatCode;
    private String description;
}
