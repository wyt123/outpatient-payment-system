package com.hospital.payment.controller;

import com.hospital.payment.common.Result;
import com.hospital.payment.dto.LoginRequest;
import com.hospital.payment.dto.LoginResponse;
import com.hospital.payment.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        try {
            LoginResponse response = authService.login(loginRequest, request);
            return Result.success("登录成功", response);
        } catch (Exception e) {
            log.error("登录失败：{}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    /**
     * 管理员登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String token) {
        try {
            authService.logout(token);
            return Result.success();
        } catch (Exception e) {
            log.error("登出失败：{}", e.getMessage());
            return Result.error("登出失败");
        }
    }

    /**
     * 刷新token
     */
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@RequestHeader("Authorization") String token) {
        try {
            LoginResponse response = authService.refreshToken(token);
            return Result.success("刷新成功", response);
        } catch (Exception e) {
            log.error("刷新token失败：{}", e.getMessage());
            return Result.error("刷新token失败");
        }
    }
}