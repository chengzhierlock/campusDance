package com.dancingclub.service;

import com.dancingclub.dto.LoginDTO;
import com.dancingclub.dto.UpdateProfileDTO;
import com.dancingclub.dto.WxLoginDTO;
import com.dancingclub.vo.LoginVO;
import com.dancingclub.vo.UserVO;

/**
 * 用户Service接口
 */
public interface UserService {

    /**
     * 用户登录（账号密码）
     *
     * @param loginDTO 登录参数
     * @return 登录响应（包含Token）
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 微信登录
     *
     * @param wxLoginDTO 微信登录参数
     * @return 登录响应（包含Token）
     */
    LoginVO wxLogin(WxLoginDTO wxLoginDTO);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    UserVO getUserById(Long id);

    /**
     * 更新用户信息
     *
     * @param userId 用户ID
     * @param updateProfileDTO 更新参数
     */
    void updateProfile(Long userId, UpdateProfileDTO updateProfileDTO);

    /**
     * 更新最后登录时间
     *
     * @param userId 用户ID
     */
    void updateLastLoginTime(Long userId);
}
