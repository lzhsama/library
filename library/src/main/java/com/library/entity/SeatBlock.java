package com.library.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class SeatBlock {
    private Integer id;
    private Integer seatId;
    private String reason;
    private LocalDateTime createTime;
    private String status;
}


