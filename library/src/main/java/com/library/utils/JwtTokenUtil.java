package com.library.utils;
import com.library.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT工具类，用于生成、解析和验证JSON Web Token
 */
@Component
public class JwtTokenUtil {

    @Value(value = "${jwt.secret}")
    private String secret; // JWT签名密钥

    @Value(value = "${jwt.accessExpiration}")
    private Long accessExpiration; // Token过期时间（秒）
    @Value(value = "${jwt.refreshExpiration}")
    private Long refreshExpiration; // Token过期时间（秒）

    /**
     * �用于签名JWT的密钥
     * @return 返回用于签名的Key对象
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * 生成accessToken的方法
     * @param user 用户对象，包含用户相关信息
     * @return 生成的令牌字符串
     */
    public String generateAcessToken(User user) {
        Map<String, Object> claims = new HashMap<>();;
        return createAccessToken(claims,user.getEmail());
    }
    /**
     * 生成refreshToken的方法
     * @param user 用户对象，包含用户相关信息
     * @return 生成的令牌字符串
     */
    public String generateRefreshToken(User user) {
        Map<String, Object> claims = new HashMap<>();;
        return createRefreshToken(claims,user.getEmail());
    }

    /**
     * 创建accessJWT令牌
     * @param claims 令牌的声明信息
     * @param subject 令牌的主题（通常是用户的Email）
     * @return 返回生成的JWT令牌字符串
     */
    private String createAccessToken(Map<String, Object> claims,String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + accessExpiration*1000))
                .signWith(getSigningKey(),SignatureAlgorithm.HS256)
                .compact();
    }
    /**
     * 创建refreshJWT令牌
     * @param claims 令牌的声明信息
     * @param subject 令牌的主题（通常是用户的Email）
     * @return 返回生成的JWT令牌字符串
     */
    private String createRefreshToken(Map<String, Object> claims,String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + refreshExpiration*1000 ))
                .signWith(getSigningKey(),SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 验证JWT令牌是否有效
     * @param token 要验证的JWT令牌
     * @param user 用户详细信息
     * @return 如果令牌有效返回true，否则返回false
     */
    public Boolean validateToken(String token,User user) {
        final String email = extractUserEmail(token);
        return (email.equals(user.getEmail()) && !isTokenExpired(token));
    }

    /**
     * 从令牌中提取用户名
     * @param token JWT令牌
     * @return 返回用户名
     */
    public String extractUserEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 从令牌中提取过期时间
     * @param token JWT令牌
     * @return 返回过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 从令牌中提取特定声明
     * @param token JWT令牌
     * @param claimsResolver 用于提取特定声明的函数
     * @return 返回提取的声明值
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    /**
     * 从JWT令牌中提取所有声明信息
     * @param token JWT令牌字符串
     * @return 包含所有声明信息的Claims对象
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                // 构建解析器
                .build()
                // 解析JWT令牌并获取其主体部分（即声明信息）
                .parseClaimsJws(token)
                // 返回Claims对象
                .getBody();
    }

    /**
     * 检查令牌是否过期
     * @param token JWT令牌
     * @return 如果令牌已过期返回true，否则返回false
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}
