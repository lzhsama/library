package com.library.dto.request.Room;

import com.library.dto.request.Seat.SeatBase;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomDetail {
    private int id;
    private String name;
    private String location;
    private int capacity;
    private boolean isActive;
    private List<SeatBase> seats;
    // GPS坐标信息
    private Double latitude;
    private Double longitude;
    private Double signInRadius;
}
