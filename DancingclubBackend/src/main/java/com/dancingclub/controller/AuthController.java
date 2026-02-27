package com.dancingclub.controller;

import com.dancingclub.common.Result;
import com.dancingclub.dto.LoginDTO;
import com.dancingclub.dto.WxLoginDTO;
import com.dancingclub.service.UserService;
import com.dancingclub.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户登录认证相关接口")
public class AuthController {

    private final UserService userService;

    /**
     * 用户登录（账号密码）
     *
     * @param loginDTO 登录参数
     * @return 登录结果
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用用户名和密码登录（管理员使用），返回JWT Token")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        log.info("用户登录请求，用户名: {}", loginDTO.getUsername());
        LoginVO loginVO = userService.login(loginDTO);
        return Result.success(loginVO);
    }

    /**
     * 微信登录
     *
     * @param wxLoginDTO 微信登录参数
     * @return 登录结果
     */
    @PostMapping("/wx-login")
    @Operation(summary = "微信登录", description = "使用微信code登录（普通用户使用），返回JWT Token")
    public Result<LoginVO> wxLogin(@Valid @RequestBody WxLoginDTO wxLoginDTO) {
        log.info("微信登录请求");
        LoginVO loginVO = userService.wxLogin(wxLoginDTO);
        return Result.success(loginVO);
    }
}
