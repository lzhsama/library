package com.library.dto.request.Reservation;

import com.library.dto.request.Seat.SeatProfile;
import com.library.dto.request.User.UserRegisterRes;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservationProfile {
    private int id;
    private SeatProfile seat;
    private UserRegisterRes user;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
    private String status;
}
