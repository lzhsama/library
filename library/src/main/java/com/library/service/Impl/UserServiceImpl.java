package com.library.service.Impl;

import com.library.dto.reponse.LoginResponse;
import com.library.dto.request.RefreshRequest;
import com.library.dto.request.User.*;
import com.library.entity.User;
import com.library.exception.BusinessException;
import com.library.exception.DuplicationException;
import com.library.exception.NotFoundException;
import com.library.exception.UnauthorizedException;
import com.library.mapper.UserMapper;
import com.library.service.CacheService;
import com.library.service.UserService;
import com.library.utils.JwtTokenUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import static com.library.exception.ErrorCode.NOT_FOUND;
import static com.library.utils.RedisConstants.*;
import static com.library.utils.UserConstans.ANONYMOUS;
import static com.library.utils.UserConstans.REGISTERED;
@Slf4j
@Service
public class UserServiceImpl implements UserService{

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private CacheService cacheService;

    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void incrementLowScores() {
        try {
            userMapper.incrementLowScores();
            // 清除所有用户缓存，确保分数及时更新
            cacheService.deleteCacheByPattern(CACHE_USER_PROFILE_KEY);
            System.out.println("信誉分恢复任务完成");
        } catch (Exception e) {
            System.out.println("信誉分任务出错：" + e.getMessage());
        }
    }
    @Transactional
    public UserRegisterRes createUser(UserCreate userCreate) {
        // 检查用户是否已存在
        User existingUser = userMapper.selectByEmail(userCreate.getEmail());
        if (existingUser != null) {
            throw new BusinessException("该邮箱已被其他用户使用");
        }
        //创建新用户
        User user = new User();
        // 生成唯一标识符
        String uuid = UUID.randomUUID().toString();
        user.setUuid(uuid);
        // 设置用户信息
        user.setEmail(userCreate.getEmail());
        user.setNickName(userCreate.getNickName());
        user.setCreateTime(LocalDateTime.now());
        user.setModifyTime(LocalDateTime.now());
        user.setAvatar("");
        //对密码进行加密
        user.setPassword(passwordEncoder.encode(userCreate.getPassword()));
        // 设置用户角色
        if (userCreate.getEmail().startsWith("anonymous_")) {
            user.setRole(ANONYMOUS);
        } else {
            user.setRole(REGISTERED);
        }
        // 插入用户到数据库
        userMapper.insert(user);
        // 构建用户响应对象
        UserRegisterRes userRegisterRes = UserRegisterRes.builder()
                .nickName(userCreate.getNickName())
                .email(userCreate.getEmail())
                .avatar(Optional.of(""))
                .uuid(uuid)
                .build();
        return userRegisterRes;
    }
    public UserProfile getUserProfile(String email) {
        // 定义缓存键
        String cacheKey = CACHE_USER_PROFILE_KEY + email;

        // 使用CacheService先从缓存获取，没有则从数据库获取
        return cacheService.getWithCache(cacheKey, CACHE_USER_PROFILE_TTL,
            () -> {
                User user = userMapper.selectByEmail(email);
                if (user == null) {
                    throw new NotFoundException("用户不存在");
                }
                return convertToUserProfile(user);
            },
            UserProfile.class
        );
    }

    public User getUserByNickname(String nickname) {
        return userMapper.selectByNickname(nickname);
    }

    public User getUserByEmail(String email) {
        return userMapper.selectByEmail(email);
    }

    public User getUserByUuid(String uuid) {
        User user = userMapper.selectByUuid(uuid);
        if(user==null){
            throw new UsernameNotFoundException("用户不存在");
        }
        return user;
    }

    @Transactional
    public UserModify modifyUser(UserModify userModify) {
        System.out.println(userModify.toString());
        String nickname = userModify.getNickName();
        String email = userModify.getEmail();
        String avatar = userModify.getAvatar();
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new BusinessException( "昵称不能为空");
        }
        if (nickname.length() > 10) {
            throw new BusinessException( "昵称长度不能超过10个字符");
        }
        if (!email.equals(user.getEmail())) {
            User existingUser = userMapper.selectByEmail(email);
            if (existingUser != null) {
                throw new BusinessException("该邮箱已被其他用户使用");
            }
            user.setEmail(email);
        }
        user.setNickName(nickname);
        user.setAvatar(avatar);
        user.setModifyTime(LocalDateTime.now());
        userMapper.update(user);

        // 清除相关的缓存
        String uuid = user.getUuid();
        cacheService.deleteCache(CACHE_USER_PROFILE_KEY + user.getEmail());

        return userModify;
    }

    public UserRole getUserRole(User user) {
        UserRole userRole = new UserRole();
        //判断role是否为空
        if (user.getRole() == null) {
            throw new NotFoundException("用户角色未找到");
        }
        userRole.setRole(user.getRole());
        return userRole;
    }

    public UserBase getNicknameByUuid(String uuid) {
        User user = userMapper.selectByUuid(uuid);
        if (user == null) {
            throw new NotFoundException("用户未找到");
        }
        UserBase userBase = new UserBase(user.getNickName(),user.getEmail());
        return userBase;
    }

    public String getUserRank(String uuid) {
        User user = userMapper.selectByUuid(uuid);
        if (user.getScore() >= 150) {
            return "vip";
        } else if (user.getScore() >= 80) {
            return "normal";
        } else {
            return "restricted";
        }
    }

    private UserProfile convertToUserProfile(User user) {
        UserProfile profile = new UserProfile();
        profile.setUuid(user.getUuid());
        profile.setEmail(user.getEmail());
        profile.setNickName(user.getNickName());
        profile.setScore(user.getScore());
        profile.setAvatar(Optional.ofNullable(user.getAvatar()));
        profile.setLateTimes(user.getLateTimes());
        profile.setAbsenceTimes(user.getAbsenceTimes());
        profile.setAttendTimes(user.getAttendTimes());
        profile.setRole(user.getRole());
        profile.setCreateTime(user.getCreateTime());
        profile.setModifyTime(user.getModifyTime());
        return profile;
    }
    public boolean checkEmailAvailable(String email, String uuid) {
        User dbUserByEmail = userMapper.selectByEmail(email);
        return dbUserByEmail == null || dbUserByEmail.getUuid().equals(uuid);
    }

    public boolean checkNicknameAvailable(String nickname, String uuid) {
        User dbUserByNickname = userMapper.selectByNickname(nickname);
        return dbUserByNickname == null || dbUserByNickname.getUuid().equals(uuid);
    }

    public boolean checkUserExists(String uuid) {
        return userMapper.selectByUuid(uuid) != null;
    }
//    public Map<String, Object> getUserRoleInfo(String user_id) {
//        Map<String, Object> response = new HashMap<>();
//        response.put("user_id", user_id);
//        String role = getUserRole(user_id);
//        if (role == null) {
//            throw new BusinessException("User not found");
//        }
//        response.put("role", role);
//        return response;
//    }
    public LoginResponse login(String email, String password) {
        // 1. 验证用户存在性和密码正确性
        User user = userMapper.selectByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new NotFoundException("用户不存在或密码错误");
        }

        // 2. 生成双token
        // access token：短期有效（15分钟）
        String accessToken = jwtTokenUtil.generateAcessToken(user);
        // refresh token：长期有效（30天），用于刷新access token
        String refreshToken = jwtTokenUtil.generateRefreshToken(user);

        // 3. 将token信息存储到Redis中，便于后续验证和刷新
        // 使用refreshToken作为key，支持多设备同时登录
        String redisKey = LOGIN_USER_KEY + refreshToken;
        Map<String, String> tokenMap = new HashMap<>();
        tokenMap.put("accessToken", accessToken);
        tokenMap.put("refreshToken", refreshToken);
        tokenMap.put("userId", user.getUuid());
        tokenMap.put("email", user.getEmail()); // 存储邮箱用于后续查找
        tokenMap.put("loginTime", String.valueOf(System.currentTimeMillis()));

        redisTemplate.opsForHash().putAll(redisKey, tokenMap);

        // 设置30天的过期时间
        redisTemplate.expire(redisKey, Duration.ofDays(30));

        return new LoginResponse(accessToken, refreshToken);
    }

    @Override
    public LoginResponse refreshToken(RefreshRequest req) {
        // 1. 验证refreshToken是否有效（未过期）
        if (jwtTokenUtil.extractExpiration(req.getRefreshToken()).before(new Date())) {
            throw new UnauthorizedException("Refresh token已过期，请重新登录");
        }

        // 2. 使用refreshToken作为key从Redis中获取存储的数据
        String oldRedisKey = LOGIN_USER_KEY + req.getRefreshToken();

        // 检查Redis中是否存在该key
        Boolean hasKey = redisTemplate.hasKey(oldRedisKey);
        if (hasKey == null || !hasKey) {
            throw new UnauthorizedException("Refresh token无效或已过期，请重新登录");
        }

        Object storedRefreshTokenObj = redisTemplate.opsForHash().get(oldRedisKey, "refreshToken");
        Object userEmailObj = redisTemplate.opsForHash().get(oldRedisKey, "email");

        // 3. 验证refreshToken是否存在且匹配，防止token被盗用
        if (storedRefreshTokenObj == null || userEmailObj == null) {
            throw new UnauthorizedException("Refresh token无效或已过期，请重新登录");
        }

        String storedRefreshToken = storedRefreshTokenObj.toString();
        String userEmail = userEmailObj.toString();

        if (!req.getRefreshToken().equals(storedRefreshToken)) {
            throw new UnauthorizedException("Refresh token不匹配，请重新登录");
        }

        // 4. 获取用户信息
        User user = this.getUserByEmail(userEmail);

        // 5. 生成新的token对（access token和refresh token）
        String newAccessToken = jwtTokenUtil.generateAcessToken(user);
        String newRefreshToken = jwtTokenUtil.generateRefreshToken(user);

        // 6. 删除旧的Redis记录
        redisTemplate.delete(oldRedisKey);

        // 7. 创建新的Redis记录，使用新的refreshToken作为key
        String newRedisKey = LOGIN_USER_KEY + newRefreshToken;
        Map<String, String> tokenMap = new HashMap<>();
        tokenMap.put("accessToken", newAccessToken);
        tokenMap.put("refreshToken", newRefreshToken);
        tokenMap.put("userId", user.getUuid());
        tokenMap.put("email", user.getEmail());
        tokenMap.put("loginTime", String.valueOf(System.currentTimeMillis()));

        redisTemplate.opsForHash().putAll(newRedisKey, tokenMap);

        // 8. 设置新的过期时间
        redisTemplate.expire(newRedisKey, Duration.ofDays(30));

        return new LoginResponse(newAccessToken, newRefreshToken);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        throw new UsernameNotFoundException("Not supported.");
    }

    @Override
    public void logout(String refreshToken) {
        // 直接删除指定的refreshToken对应的Redis key
        String redisKey = LOGIN_USER_KEY + refreshToken;
        redisTemplate.delete(redisKey);

        // 清除SecurityContext
        SecurityContextHolder.clearContext();
    }
}
