package com.library.dto.request.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Optional;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfile extends UserBase {
    private String uuid;
    private LocalDateTime createTime;
    private LocalDateTime modifyTime;
    private String role;
    private double score;
    private int lateTimes;
    private int absenceTimes;
    private int attendTimes;
    private int reservationTimes;
    private Optional<String> avatar = Optional.empty();
}
