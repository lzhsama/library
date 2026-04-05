package com.library.service;

import com.library.dto.reponse.LoginResponse;
import com.library.dto.request.RefreshRequest;
import com.library.dto.request.User.*;
import com.library.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Map;


/**
 * 用户服务接口
 * 该接口定义了用户相关的业务方法，包括用户创建、查询、修改等功能
 */
public interface UserService extends UserDetailsService {
    /**
     * 增加低分用户的分数
     * 用于系统定期更新用户积分
     */
    void incrementLowScores();
    /**
     * 创建新用户
     * @param userCreate 包含用户创建信息的DTO对象
     * @return 创建成功的用户实体
     */
    UserRegisterRes createUser(UserCreate userCreate);
    /**
     * 获取用户资料
     * @param email 用户的邮箱地址
     * @return 包含用户详细信息的UserProfile对象
     */
    UserProfile getUserProfile(String email);
    /**
     * 根据昵称获取用户
     * @param nickname 用户的昵称
     * @return 对应的用户实体
     */
    User getUserByNickname(String nickname);
    /**
     * 根据邮箱获取用户
     * @param email 用户的邮箱地址
     * @return 对应的用户实体
     */
    User getUserByEmail(String email);
    /**
     * 根据UUID获取用户
     * @param uuid 用户的唯一标识符
     * @return 对应的用户实体
     */
    User getUserByUuid(String uuid);
    /**
     * 修改用户信息
     * @param userModify 包含用户修改信息的DTO对象
     * @return 修改后的用户实体
     */
    UserModify modifyUser(UserModify userModify);
    /**
     * 获取当前用户的角色
     * @param user 当前登录的用户
     * @return 用户角色的字符串表示
     */
    UserRole getUserRole(User user);
    /**
     * 根据UUID获取用户昵称
     * @param uuid 用户的唯一标识符
     * @return 用户昵称
     */
    UserBase getNicknameByUuid(String uuid);
    /**
     * 获取用户等级
     * @param uuid 用户的唯一标识符
     * @return 用户等级的字符串表示
     */
    String getUserRank(String uuid);
/**
 * 登录方法
 * @param email 用户邮箱地址
 * @param password 用户密码
 * @return 登录成功返回用户信息字符串，登录失败返回错误提示字符串
 */
    LoginResponse login (String email, String password);

    LoginResponse refreshToken(RefreshRequest req);

    /**
     * 用户登出
     * @param refreshToken 刷新令牌
     * 撤销用户的token，使其失效
     */
    void logout(String refreshToken);
}
