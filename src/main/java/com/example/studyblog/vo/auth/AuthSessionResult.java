package com.example.studyblog.vo.auth;

public record AuthSessionResult(LoginVO loginInfo, String refreshToken) {
}
