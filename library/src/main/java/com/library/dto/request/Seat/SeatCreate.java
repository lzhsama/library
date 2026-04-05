package com.library.dto.request.Seat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatCreate {
    private String code;
    private String description;
    private int studyRoomId;
}
