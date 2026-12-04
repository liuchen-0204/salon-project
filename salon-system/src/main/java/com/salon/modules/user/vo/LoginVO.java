package com.salon.modules.user.vo;

import lombok.Data;

/**
 * 登录响应
 */
@Data
public class LoginVO {

    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Integer role;
    private String token;

    public LoginVO(Long userId, String username, String nickname, String avatar, Integer role, String token) {
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.avatar = avatar;
        this.role = role;
        this.token = token;
    }
}
