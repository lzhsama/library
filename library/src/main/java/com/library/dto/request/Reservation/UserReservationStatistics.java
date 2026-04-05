package com.library.dto.request.Reservation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户预约统计信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserReservationStatistics {
    private String userid;
    private String nickname;
    private String email;
    private Integer total;
    private Integer completed;
    private Integer absent;
    private Integer late;
    private Integer active;
}
