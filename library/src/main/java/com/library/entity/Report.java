package com.library.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Report {
    private Integer id;
    private String reporterId;
    private String reportedId;
    private Integer seatId;
    private Integer roomId;
    private String description;
    private LocalDateTime createTime;
    private String status;
}


