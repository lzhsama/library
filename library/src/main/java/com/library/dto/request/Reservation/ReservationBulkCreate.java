package com.library.dto.request.Reservation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservationBulkCreate {
    private int seatId;
    private int roomId;
    private List<TimeSlot> timeList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TimeSlot {
        private String date;
        private String time; // "08:00-09:00"
    }
}

