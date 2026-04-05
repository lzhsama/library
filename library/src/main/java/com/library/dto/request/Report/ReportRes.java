package com.library.dto.request.Report;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportRes {
    private int id;
    private String reporterId;
    private int seatId;
    private int roomId;
    private String description;
    private LocalDateTime createTime;
    private String status;
}
