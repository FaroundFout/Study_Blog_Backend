package com.example.studyblog.service;

import com.example.studyblog.dto.auth.ChangePasswordRequest;
import com.example.studyblog.dto.auth.LoginRequest;
import com.example.studyblog.vo.auth.AdminUserVO;
import com.example.studyblog.vo.auth.AuthSessionResult;

public interface AuthService {

    AuthSessionResult login(LoginRequest request, String ipAddress, String userAgent);

    AuthSessionResult refresh(String refreshToken, String ipAddress, String userAgent);

    AdminUserVO getCurrentUser();

    void logout(String accessToken, String refreshToken);

    void changePassword(ChangePasswordRequest request, String accessToken, String refreshToken);
}
