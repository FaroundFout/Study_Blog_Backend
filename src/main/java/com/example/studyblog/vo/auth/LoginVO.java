package com.example.studyblog.vo.auth;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private String tokenType;
    private Long expiresIn;
    private Long refreshExpiresIn;
    private AdminUserVO userInfo;
}
