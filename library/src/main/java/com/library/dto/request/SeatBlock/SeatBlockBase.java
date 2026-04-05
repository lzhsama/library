package com.library.dto.request.SeatBlock;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SeatBlockBase extends SeatBlockCreate{
    private int id;
    private LocalDateTime createTime;
    private String status;
}
