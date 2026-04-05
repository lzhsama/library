package com.library.utils;

import com.library.entity.User;
import com.library.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/**
 * JWT请求过滤器
 * 继承自OncePerRequestFilter，确保每个请求只通过一次此过滤器
 * 用于验证请求中的JWT令牌并设置用户认证信息
 */
@Component
public class JwtRequestFilter extends OncePerRequestFilter{
    // 用户详情服务接口，用于加载用户信息
    @Lazy
    private final UserService userService;
    // JWT工具类，用于处理令牌相关操作
    private final JwtTokenUtil jwtTokenUtil;

    /**
     * 确定是否应跳过过滤器
     * @param request
     * @return
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        return path.equals("/users/login/")
                || path.equals("/users/register/")
                || path.equals("/users/refresh")
                || path.startsWith("/swagger")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/webjars");
    }
    /**
     * 构造函数，通过依赖注入方式注入UserDetailsService和JwtTokenUtil
     *
     * @param userService
     * @param jwtTokenUtil       JWT工具类
     */
    public JwtRequestFilter(UserService userService, JwtTokenUtil jwtTokenUtil) {
        this.userService = userService;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    /**
     * 核心过滤方法，用于处理每个请求
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param chain 过滤器链
     * @throws ServletException Servlet异常
     * @throws IOException IO异常
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }
        String jwt = authHeader.substring(7);
        try {
            String email = jwtTokenUtil.extractUserEmail(jwt);
            if (email != null &&
                    SecurityContextHolder.getContext().getAuthentication() == null) {
                User user = userService.getUserByEmail(email);
                if (jwtTokenUtil.validateToken(jwt, user)) {
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    user, null, user.getAuthorities());
                    auth.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    // JWT验证失败，返回401
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}");
                    return;
                }
            }
        } catch (Exception e) {
            // JWT解析异常，返回401
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"Token格式错误\",\"data\":null}");
            return;
        }

        chain.doFilter(request, response);
    }

}
