package com.library.dto.request.Seat;

import com.library.dto.request.User.UserBase;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatStatus {
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private UserBase user;
}
