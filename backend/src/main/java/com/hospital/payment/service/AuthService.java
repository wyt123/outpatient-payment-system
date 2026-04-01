package com.hospital.payment.service;

import com.hospital.payment.dto.LoginRequest;
import com.hospital.payment.dto.LoginResponse;
import com.hospital.payment.entity.SysAdmin;

import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {
    
    /**
     * 管理员登录
     */
    LoginResponse login(LoginRequest loginRequest, HttpServletRequest request);
    
    /**
     * 管理员登出
     */
    void logout(String token);
    
    /**
     * 刷新token
     */
    LoginResponse refreshToken(String token);
}