package com.hospital.payment.service.impl;

import com.hospital.payment.dto.LoginRequest;
import com.hospital.payment.dto.LoginResponse;
import com.hospital.payment.entity.SysAdmin;
import com.hospital.payment.entity.SysLoginLog;
import com.hospital.payment.mapper.SysAdminMapper;
import com.hospital.payment.mapper.SysLoginLogMapper;
import com.hospital.payment.service.AuthService;
import com.hospital.payment.util.IpUtil;
import com.hospital.payment.util.JwtTokenUtil;
import com.hospital.payment.util.Md5Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private SysAdminMapper adminMapper;
    
    @Autowired
    private SysLoginLogMapper loginLogMapper;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Value("${login.max-retry:5}")
    private Integer maxRetry;
    
    @Value("${login.lock-time:1800000}")
    private Long lockTime; // 锁定时间（毫秒）

    @Override
    public LoginResponse login(LoginRequest loginRequest, HttpServletRequest request) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();
        String ip = IpUtil.getIpAddress(request);
        
        // 记录登录日志
        SysLoginLog loginLog = new SysLoginLog();
        loginLog.setUsername(username);
        loginLog.setLoginIp(ip);
        loginLog.setLoginLocation(IpUtil.getIpLocation(ip));
        loginLog.setBrowser(IpUtil.getBrowser(request));
        loginLog.setOs(IpUtil.getOs(request));
        loginLog.setLoginTime(LocalDateTime.now());
        
        try {
            // 查询管理员
            SysAdmin admin = adminMapper.selectByUsername(username);
            if (admin == null) {
                loginLog.setStatus(0);
                loginLog.setMessage("用户不存在");
                loginLogMapper.insert(loginLog);
                throw new RuntimeException("用户名或密码错误");
            }
            
            // 检查账户状态
            if (admin.getStatus() == 0) {
                loginLog.setStatus(0);
                loginLog.setMessage("账户已被禁用");
                loginLogMapper.insert(loginLog);
                throw new RuntimeException("账户已被禁用");
            }
            
            // 检查账户是否被锁定
            if (admin.getLockTime() != null && admin.getLockTime().isAfter(LocalDateTime.now())) {
                loginLog.setStatus(0);
                loginLog.setMessage("账户已被锁定，请稍后再试");
                loginLogMapper.insert(loginLog);
                throw new RuntimeException("账户已被锁定，请稍后再试");
            }
            
            // 验证密码（前端已加密，直接比较）
            if (!password.equals(admin.getPassword())) {
                // 密码错误，增加失败次数
                adminMapper.increaseLoginFailCount(username);
                
                // 检查是否达到最大失败次数
                SysAdmin updatedAdmin = adminMapper.selectByUsername(username);
                if (updatedAdmin.getLoginFailCount() >= maxRetry) {
                    // 锁定账户
                    LocalDateTime lockUntil = LocalDateTime.now().plusSeconds(lockTime / 1000);
                    adminMapper.lockAccount(username, lockUntil);
                    
                    loginLog.setStatus(0);
                    loginLog.setMessage("密码错误次数过多，账户已被锁定30分钟");
                    loginLogMapper.insert(loginLog);
                    throw new RuntimeException("密码错误次数过多，账户已被锁定30分钟");
                }
                
                loginLog.setStatus(0);
                loginLog.setMessage("密码错误");
                loginLogMapper.insert(loginLog);
                throw new RuntimeException("用户名或密码错误");
            }
            
            // 登录成功，重置失败次数
            adminMapper.resetLoginFailCount(username);
            
            // 更新登录信息
            admin.setLastLoginTime(LocalDateTime.now());
            admin.setLastLoginIp(ip);
            adminMapper.updateLoginInfo(admin);
            
            // 生成JWT令牌
            String token = jwtTokenUtil.generateToken(username, admin.getRealName());
            
            // 记录登录成功日志
            loginLog.setStatus(1);
            loginLog.setMessage("登录成功");
            loginLogMapper.insert(loginLog);
            
            return new LoginResponse(token, lockTime, username, admin.getRealName(), admin.getRole());
            
        } catch (RuntimeException e) {
            log.error("登录失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("登录异常", e);
            loginLog.setStatus(0);
            loginLog.setMessage("登录异常");
            loginLogMapper.insert(loginLog);
            throw new RuntimeException("登录失败，请稍后再试");
        }
    }

    @Override
    public void logout(String token) {
        // 这里可以实现token黑名单机制
        // 目前简单处理，由前端清除token
        log.info("用户登出");
    }

    @Override
    public LoginResponse refreshToken(String token) {
        try {
            // 验证token是否有效
            String username = jwtTokenUtil.getUsernameFromToken(token);
            if (username == null) {
                throw new RuntimeException("token无效");
            }
            
            // 查询用户信息
            SysAdmin admin = adminMapper.selectByUsername(username);
            if (admin == null || admin.getStatus() == 0) {
                throw new RuntimeException("用户不存在或已被禁用");
            }
            
            // 刷新token
            String newToken = jwtTokenUtil.refreshToken(token);
            
            return new LoginResponse(newToken, lockTime, username, admin.getRealName(), admin.getRole());
            
        } catch (Exception e) {
            log.error("刷新token失败", e);
            throw new RuntimeException("刷新token失败");
        }
    }
}