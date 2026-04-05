package com.library.dto.request.Seat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatReservation {
    private int id;
    private String code;
    private List<SeatStatus> statusInfo;
}
