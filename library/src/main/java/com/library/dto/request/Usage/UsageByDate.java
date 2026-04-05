package com.library.dto.request.Usage;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsageByDate {
    private int roomId;
    private String roomName;
    private int reservedSlots;
    private int totalSlots;

}
