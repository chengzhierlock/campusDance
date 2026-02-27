package com.dancingclub.interceptor;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.dancingclub.exception.ServiceException;
import com.dancingclub.util.JwtUtil;
import com.dancingclub.util.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT认证拦截器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        // 放行 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }

        // 放行 GET 请求的课程查询接口（公开接口，不需要登录）
        if ("GET".equalsIgnoreCase(method) && uri.startsWith("/api/courses")) {
            return true;
        }

        // 获取请求头中的Authorization
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("请求缺少Authorization头或格式不正确: {}", uri);
            throw new ServiceException(401, "请先登录");
        }

        // 提取Token
        String token = authHeader.substring(7);

        // 验证Token
        DecodedJWT decodedJWT = jwtUtil.verifyToken(token);
        if (decodedJWT == null) {
            log.warn("Token验证失败: {}", uri);
            throw new ServiceException(401, "登录已过期，请重新登录");
        }

        // 检查Token是否过期
        if (jwtUtil.isTokenExpired(token)) {
            log.warn("Token已过期: {}", uri);
            throw new ServiceException(401, "登录已过期，请重新登录");
        }

        // 获取用户信息并设置到上下文
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);
        String role = jwtUtil.getRoleFromToken(token);

        log.info("JWT解析 - 用户ID: {}, 用户名: {}, 角色: {}", userId, username, role);

        UserContext.setCurrentUser(userId, username, role);

        log.info("UserContext设置 - 用户ID: {}, 角色: {}", UserContext.getCurrentUserId(), UserContext.getCurrentRole());

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求完成后清除ThreadLocal，防止内存泄漏
        UserContext.clear();
    }
}
