package com.library.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Seat {
    private Integer id;
    private String code;
    private String description;
    private Integer studyRoomId;
}
