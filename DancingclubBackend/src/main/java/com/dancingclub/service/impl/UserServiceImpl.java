package com.dancingclub.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dancingclub.dto.LoginDTO;
import com.dancingclub.dto.UpdateProfileDTO;
import com.dancingclub.dto.WxLoginDTO;
import com.dancingclub.entity.User;
import com.dancingclub.exception.ServiceException;
import com.dancingclub.mapper.UserMapper;
import com.dancingclub.service.UserService;
import com.dancingclub.util.JwtUtil;
import com.dancingclub.vo.LoginVO;
import com.dancingclub.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

/**
 * 用户Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 从配置文件读取微信小程序配置
    @Value("${wx.app-id}")
    private String wxAppId;

    @Value("${wx.app-secret}")
    private String wxAppSecret;

    private static final String WX_JSCODE2SESSION_URL = 
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        log.info("用户登录，用户名: {}", loginDTO.getUsername());

        // 查询用户
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            log.warn("登录失败，用户不存在: {}", loginDTO.getUsername());
            throw new ServiceException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            log.warn("登录失败，用户已被禁用: {}", loginDTO.getUsername());
            throw new ServiceException("账号已被禁用，请联系管理员");
        }

        // 验证密码
        boolean matches = passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());
        if (!matches) {
            log.warn("登录失败，密码错误: {}", loginDTO.getUsername());
            throw new ServiceException("用户名或密码错误");
        }

        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 更新最后登录时间
        updateLastLoginTime(user.getId());

        // 转换为VO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);

        log.info("用户登录成功: {}", loginDTO.getUsername());
        return new LoginVO(token, "Bearer", userVO);
    }

    @Override
    public LoginVO wxLogin(WxLoginDTO wxLoginDTO) {
        log.info("微信登录，code: {}", wxLoginDTO.getCode());

        // 检查配置是否正确读取
        if ("your-app-id".equals(wxAppId) || wxAppId == null) {
            log.error("微信AppID未配置");
            throw new ServiceException("微信登录配置错误");
        }

        // 1. 调用微信接口获取 openid 和 session_key
        String url = String.format(WX_JSCODE2SESSION_URL, wxAppId, wxAppSecret, wxLoginDTO.getCode());
        log.info("请求微信接口: {}", url.replace(wxAppSecret, "***"));
        
        RestTemplate restTemplate = new RestTemplate();
        // 使用 String 接收，避免 Content-Type 问题
        String responseStr = restTemplate.getForObject(url, String.class);
        log.info("微信接口返回: {}", responseStr);
        
        // 使用 Hutool JSON 解析
        JSONObject wxResponse = JSONUtil.parseObj(responseStr);

        // 检查是否有错误码
        if (wxResponse.containsKey("errcode")) {
            Integer errcode = wxResponse.getInt("errcode");
            if (errcode != 0) {
                String errmsg = wxResponse.getStr("errmsg");
                log.error("微信登录失败，错误码: {}, 错误信息: {}", errcode, errmsg);
                throw new ServiceException("微信登录失败: " + errmsg);
            }
        }

        String openid = wxResponse.getStr("openid");
        String sessionKey = wxResponse.getStr("session_key");

        if (openid == null || openid.isEmpty()) {
            log.error("微信登录失败，未获取到 openid");
            throw new ServiceException("微信登录失败，请重试");
        }

        log.info("微信登录成功，openid: {}", openid);

        // 2. 根据 openid 查询用户
        User user = userMapper.selectByOpenid(openid);

        // 3. 如果用户不存在，自动注册
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setSessionKey(sessionKey);
            user.setNickname(wxLoginDTO.getNickname());
            user.setAvatarUrl(wxLoginDTO.getAvatarUrl());
            user.setRole("user");
            user.setStatus(1);
            userMapper.insert(user);
            log.info("新用户注册成功，openid: {}", openid);
        } else {
            // 更新 session_key
            user.setSessionKey(sessionKey);
            if (wxLoginDTO.getNickname() != null) {
                user.setNickname(wxLoginDTO.getNickname());
            }
            if (wxLoginDTO.getAvatarUrl() != null) {
                user.setAvatarUrl(wxLoginDTO.getAvatarUrl());
            }
            userMapper.updateById(user);
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new ServiceException("账号已被禁用，请联系管理员");
        }

        // 4. 生成JWT Token
        String username = user.getUsername() != null ? user.getUsername() : user.getOpenid();
        String token = jwtUtil.generateToken(user.getId(), username, user.getRole());

        // 5. 更新最后登录时间
        updateLastLoginTime(user.getId());

        // 6. 转换为VO
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);

        log.info("微信登录成功，用户ID: {}", user.getId());
        return new LoginVO(token, "Bearer", userVO);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileDTO updateProfileDTO) {
        log.info("更新用户信息，用户ID: {}", userId);

        User user = new User();
        user.setId(userId);
        user.setNickname(updateProfileDTO.getNickname());
        user.setAvatarUrl(updateProfileDTO.getAvatarUrl());

        userMapper.updateById(user);
        log.info("用户信息更新成功，用户ID: {}", userId);
    }

    @Override
    public void updateLastLoginTime(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);
    }
}
