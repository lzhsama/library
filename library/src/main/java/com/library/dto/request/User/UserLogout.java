package com.library.dto.request.User;

import lombok.Data;

/**
 * 用户登出请求DTO
 */
@Data
public class UserLogout {
    /**
     * 刷新令牌
     */
    private String refreshToken;
}
