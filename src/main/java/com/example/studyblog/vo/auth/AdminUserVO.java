package com.example.studyblog.vo.auth;

import lombok.Data;

@Data
public class AdminUserVO {

    private Long id;
    private String username;
    private String nickname;
    private String role;
    private String avatar;
}
