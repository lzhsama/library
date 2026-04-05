package com.library.dto.request.Reservation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservationTimeUpdate {
    private int id;
    private String date;
    private int startHour;
    private int endHour;
}
