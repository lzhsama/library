package com.library.controller;

import com.library.dto.reponse.LoginResponse;
import com.library.dto.reponse.Result;
import com.library.dto.request.RefreshRequest;
import com.library.dto.request.User.*;
import com.library.dto.request.User.UserLogout;
import com.library.entity.User;
import com.library.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/users")
@Tag(name = "用户管理", description = "用户登录、注册、信息管理等相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户登录", description = "通过邮箱和密码进行用户登录")
    @PostMapping("/login/")
    public Result<LoginResponse> login(@RequestBody UserLogin userLogin ){
        return Result.success(userService.login(userLogin.getEmail(), userLogin.getPassword()));
    }
    @Operation(summary = "用户注册", description = "创建新用户账号")
    @PostMapping("/register/")
    public Result<UserRegisterRes> createUser(@RequestBody UserCreate user) {
        return Result.success(userService.createUser(user));
    }


    @Operation(summary = "获取用户资料", description = "根据邮箱获取用户的详细信息")
    @Parameters({
        @Parameter(name = "email", description = "用户邮箱", required = true)
    })
    @GetMapping("/profile/{email}/")
    public Result<UserProfile> getUserProfile(@PathVariable String email) {
        return Result.success(userService.getUserProfile(email));
    }

    @Operation(summary = "修改用户信息", description = "修改当前登录用户的个人信息")
    @PostMapping("/modify/")
    public Result<UserModify> updateCurrentUserInfo(
            @RequestBody UserModify userModify) {
        return Result.success(userService.modifyUser(userModify));
    }

    @Operation(summary = "获取用户等级", description = "获取当前登录用户的等级信息")
    @GetMapping("/rank/")
    public Result<String> getUserRank() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String uuid = currentUser.getUuid();
        return Result.success(userService.getUserRank(uuid));
    }

    @Operation(summary = "获取用户角色", description = "获取当前登录用户的角色信息")

    @GetMapping("/role/")
    public Result<UserRole> getUserRole(@AuthenticationPrincipal User user) {
        return Result.success(userService.getUserRole(user));
    }

    @Operation(summary = "获取用户昵称", description = "根据用户UUID获取用户的昵称信息")
    @Parameters({
        @Parameter(name = "uuid", description = "用户UUID", required = true)
    })
    @GetMapping("/nickname/{uuid}")
    public Result<UserBase> getNickname(@PathVariable String uuid) {
        return Result.success(userService.getNicknameByUuid(uuid));
    }
    @Operation(summary = "刷新访问令牌", description = "使用刷新令牌获取新的访问令牌")
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@RequestBody RefreshRequest req) {
        return Result.success(userService.refreshToken(req));
    }

    @Operation(summary = "验证用户认证状态", description = "验证当前用户的访问令牌是否有效")
    @GetMapping("/verify")
    public Result<Map<String, Object>> verifyToken() {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        result.put("email", currentUser.getEmail());
        result.put("role", currentUser.getRole());
        return Result.success(result);
    }

    @Operation(summary = "用户登出", description = "撤销用户的访问令牌和刷新令牌")
    @PostMapping("/logout")
    public Result<String> logout(@RequestBody(required = false) UserLogout userLogout) {
        // 如果提供了refreshToken，则清除对应的Redis数据
        if (userLogout != null && userLogout.getRefreshToken() != null && !userLogout.getRefreshToken().trim().isEmpty()) {
            userService.logout(userLogout.getRefreshToken());
        }

        return Result.success("登出成功");
    }
}