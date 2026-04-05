package com.library.dto.request.Reservation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReservationSignIn {
    // 用户GPS位置
    private Double userLatitude;   // 用户纬度
    private Double userLongitude;  // 用户经度

    // 可选：位置精度信息
    private Double accuracy;       // 位置精度(米)
    private String provider;       // 位置提供者(GPS/Network)
}
