package com.dancingclub.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 微信登录DTO
 */
@Data
public class WxLoginDTO {

    /**
     * 微信登录临时凭证
     */
    @NotBlank(message = "微信登录凭证不能为空")
    private String code;

    /**
     * 用户昵称（可选）
     */
    private String nickname;

    /**
     * 用户头像URL（可选）
     */
    private String avatarUrl;
}
