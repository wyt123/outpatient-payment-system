package com.hospital.payment.service;

import com.hospital.payment.dto.UserCreateRequest;
import com.hospital.payment.dto.UserQueryRequest;
import com.hospital.payment.dto.UserUpdateRequest;
import com.hospital.payment.dto.ProfileUpdateRequest;
import com.hospital.payment.dto.PasswordChangeRequest;
import com.hospital.payment.entity.SysAdmin;
import com.github.pagehelper.PageInfo;

public interface UserService {
    
    /**
     * 分页查询用户列表
     */
    PageInfo<SysAdmin> getUserList(UserQueryRequest request);
    
    /**
     * 根据ID获取用户信息
     */
    SysAdmin getUserById(Long id);
    
    /**
     * 创建用户
     */
    void createUser(UserCreateRequest request);
    
    /**
     * 更新用户信息
     */
    void updateUser(UserUpdateRequest request);
    
    /**
     * 删除用户
     */
    void deleteUser(Long id);
    
    /**
     * 检查用户名是否已存在
     */
    boolean checkUsernameExists(String username);
    
    /**
     * 根据用户名获取用户信息
     */
    SysAdmin getUserByUsername(String username);
    
    /**
     * 更新当前用户个人信息
     */
    void updateProfile(String username, ProfileUpdateRequest request);
    
    /**
     * 修改当前用户密码
     */
    void changePassword(String username, PasswordChangeRequest request);
}