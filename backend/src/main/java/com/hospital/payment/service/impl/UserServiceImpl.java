package com.hospital.payment.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hospital.payment.dto.UserCreateRequest;
import com.hospital.payment.dto.UserQueryRequest;
import com.hospital.payment.dto.UserUpdateRequest;
import com.hospital.payment.dto.ProfileUpdateRequest;
import com.hospital.payment.dto.PasswordChangeRequest;
import com.hospital.payment.entity.SysAdmin;
import com.hospital.payment.mapper.SysAdminMapper;
import com.hospital.payment.service.UserService;
import com.hospital.payment.util.Md5Util;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private SysAdminMapper sysAdminMapper;

    @Override
    public PageInfo<SysAdmin> getUserList(UserQueryRequest request) {
        // 使用PageHelper进行分页
        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        
        // 查询用户列表
        List<SysAdmin> userList = sysAdminMapper.selectByQuery(request);
        
        return new PageInfo<>(userList);
    }

    @Override
    public SysAdmin getUserById(Long id) {
        return sysAdminMapper.selectById(id);
    }

    @Override
    @Transactional
    public void createUser(UserCreateRequest request) {
        // 检查用户名是否已存在
        if (checkUsernameExists(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 创建用户对象
        SysAdmin user = new SysAdmin();
        BeanUtils.copyProperties(request, user);
        
        // 密码加密
        user.setPassword(Md5Util.encrypt(request.getPassword()));
        
        // 设置创建时间
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        // 初始化登录失败次数为0
        user.setLoginFailCount(0);
        
        // 保存用户
        sysAdminMapper.insert(user);
    }

    @Override
    @Transactional
    public void updateUser(UserUpdateRequest request) {
        // 检查用户是否存在
        SysAdmin existingUser = sysAdminMapper.selectById(request.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 更新用户信息
        BeanUtils.copyProperties(request, existingUser);
        existingUser.setUpdateTime(LocalDateTime.now());
        
        // 保存更新
        sysAdminMapper.updateById(existingUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        // 检查用户是否存在
        SysAdmin user = sysAdminMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 删除用户
        sysAdminMapper.deleteById(id);
    }

    @Override
    public boolean checkUsernameExists(String username) {
        SysAdmin user = sysAdminMapper.selectByUsername(username);
        return user != null;
    }
    
    @Override
    public SysAdmin getUserByUsername(String username) {
        return sysAdminMapper.selectByUsername(username);
    }
    
    @Override
    @Transactional
    public void updateProfile(String username, ProfileUpdateRequest request) {
        // 查找用户
        SysAdmin user = sysAdminMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 更新个人信息
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setUpdateTime(LocalDateTime.now());
        
        // 保存更新
        sysAdminMapper.updateById(user);
    }
    
    @Override
    @Transactional
    public void changePassword(String username, PasswordChangeRequest request) {
        // 查找用户
        SysAdmin user = sysAdminMapper.selectByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证当前密码
        String encryptedOldPassword = Md5Util.encrypt(request.getOldPassword());
        if (!encryptedOldPassword.equals(user.getPassword())) {
            throw new RuntimeException("当前密码不正确");
        }
        
        // 更新密码
        user.setPassword(Md5Util.encrypt(request.getNewPassword()));
        user.setUpdateTime(LocalDateTime.now());
        
        // 保存更新
        sysAdminMapper.updateById(user);
    }
}