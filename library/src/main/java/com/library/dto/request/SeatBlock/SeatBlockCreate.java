package com.library.dto.request.SeatBlock;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatBlockCreate {
    private int seatId;
    private String reason;
}
