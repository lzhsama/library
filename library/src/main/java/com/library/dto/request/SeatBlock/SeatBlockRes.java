package com.library.dto.request.SeatBlock;

import com.library.dto.request.Seat.SeatBase;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatBlockRes {
    private int id;
    private SeatBase seat;
    private LocalDateTime createTime;
    private String reason;
    private String status;
}
