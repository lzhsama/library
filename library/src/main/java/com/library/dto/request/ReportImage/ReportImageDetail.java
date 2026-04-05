package com.library.dto.request.ReportImage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReportImageDetail extends ReportImageBase{
    private int reportId;
    private int id;
    private String reporterId;
    private LocalDateTime createTime;
}
