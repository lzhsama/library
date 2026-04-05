package com.library.dto.request.Seat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatDetail {
    private int id;
    private String code;
    private String status;
    private int studyRoomId;
    private String disabledReason;
}
