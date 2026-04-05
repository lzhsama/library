package com.library.dto.request.User;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Optional;
@Data
@SuperBuilder
@NoArgsConstructor
public class UserRegisterRes extends UserBase{
    private Optional<String> avatar;
    private String uuid;
}
