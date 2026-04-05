package com.library.dto.request.Room;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.library.dto.request.Seat.SeatReservation;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoomShow {
    private int id;
    private String name;
    private String location;
    private int capacity;
    private boolean isActive;
    private List<SeatReservation> seats;
}
