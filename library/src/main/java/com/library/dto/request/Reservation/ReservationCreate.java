package com.library.dto.request.Reservation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservationCreate {
    private int seatId;
    private int roomId;
    private String date;
    private int startHour;
    private int endHour;
}
