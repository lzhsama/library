package com.library.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReportImage {
    private Integer id;
    private String reporterId;
    private Integer reportId;
    private String url;
    private String name;
    private LocalDateTime createTime;
}


