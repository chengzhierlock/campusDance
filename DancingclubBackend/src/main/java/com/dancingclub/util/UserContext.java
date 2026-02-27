package com.dancingclub.util;

import lombok.extern.slf4j.Slf4j;

/**
 * 用户上下文工具类
 * 使用ThreadLocal存储当前登录用户信息
 */
@Slf4j
public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前用户ID
     *
     * @param userId 用户ID
     */
    public static void setCurrentUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        return USER_ID_HOLDER.get();
    }

    /**
     * 设置当前用户名
     *
     * @param username 用户名
     */
    public static void setCurrentUsername(String username) {
        USERNAME_HOLDER.set(username);
    }

    /**
     * 获取当前用户名
     *
     * @return 用户名
     */
    public static String getCurrentUsername() {
        return USERNAME_HOLDER.get();
    }

    /**
     * 设置当前用户角色
     *
     * @param role 角色
     */
    public static void setCurrentRole(String role) {
        ROLE_HOLDER.set(role);
    }

    /**
     * 获取当前用户角色
     *
     * @return 角色
     */
    public static String getCurrentRole() {
        return ROLE_HOLDER.get();
    }

    /**
     * 设置当前用户信息
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param role     角色
     */
    public static void setCurrentUser(Long userId, String username, String role) {
        setCurrentUserId(userId);
        setCurrentUsername(username);
        setCurrentRole(role);
    }

    /**
     * 清除当前用户信息
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
        USERNAME_HOLDER.remove();
        ROLE_HOLDER.remove();
    }
}
