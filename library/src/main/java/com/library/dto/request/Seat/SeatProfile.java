package com.library.dto.request.Seat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatProfile {
    private int id;
    private String code;
    private int studyRoomId;
    private String disabledReason;
}
