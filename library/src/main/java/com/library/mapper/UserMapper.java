package com.library.mapper;

import com.library.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    void incrementLowScores();
    void insert(User user);
    void update(User user);
/**
 * 根据邮箱地址查询用户信息的方法
 * @param email 用户邮箱地址，作为查询条件
 * @return 返回对应用邮箱地址的User对象，如果未找到则可能返回null
 */
    User selectByEmail(@Param("email") String email);
    User selectByNickname(@Param("nickname") String nickname);
    User selectByUuid(@Param("uuid") String uuid);

    /**
     * 根据UUID列表查询用户
     * @param uuids UUID列表
     * @return 用户列表
     */
    List<User> selectByUuids(@Param("uuids") List<String> uuids);

    /**
     * 更新用户的信誉分和缺席次数
     * @param uuid 用户UUID
     * @param scoreChange 信誉分变化量（负数表示扣分）
     */
    void updateScoreAndAbsenceTimes(@Param("uuid") String uuid, @Param("scoreChange") Float scoreChange);
}
