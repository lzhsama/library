package com.library.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Room {
    private Integer id;
    private String name;
    private String location;
    private Integer capacity;
    private Boolean isActive;
    // GPS坐标
    private Double latitude;   // 纬度
    private Double longitude;  // 经度
    private Double signInRadius; // 签到半径(米)，默认50米
}
