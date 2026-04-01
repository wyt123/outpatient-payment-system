package com.hospital.payment.controller;

import com.github.pagehelper.PageInfo;
import com.hospital.payment.common.Result;
import com.hospital.payment.dto.PasswordChangeRequest;
import com.hospital.payment.dto.ProfileUpdateRequest;
import com.hospital.payment.dto.UserCreateRequest;
import com.hospital.payment.dto.UserQueryRequest;
import com.hospital.payment.dto.UserUpdateRequest;
import com.hospital.payment.entity.SysAdmin;
import com.hospital.payment.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表
     */
    @GetMapping
    public Result<Map<String, Object>> getUserList(@Valid UserQueryRequest request) {
        PageInfo<SysAdmin> pageInfo = userService.getUserList(request);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageInfo.getList());
        result.put("total", pageInfo.getTotal());
        result.put("pageNum", pageInfo.getPageNum());
        result.put("pageSize", pageInfo.getPageSize());
        result.put("pages", pageInfo.getPages());
        
        return Result.success(result);
    }

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/{id}")
    public Result<SysAdmin> getUserById(@PathVariable Long id) {
        SysAdmin user = userService.getUserById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 创建用户
     */
    @PostMapping
    public Result<String> createUser(@Valid @RequestBody UserCreateRequest request) {
        userService.createUser(request);
        return Result.success("创建成功");
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public Result<String> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        request.setId(id);
        userService.updateUser(request);
        return Result.success("更新成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功");
    }

    /**
     * 检查用户名是否已存在
     */
    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.checkUsernameExists(username);
        return Result.success(exists);
    }

    /**
     * 获取当前用户个人信息
     */
    @GetMapping("/profile")
    public Result<SysAdmin> getCurrentUserProfile() {
        // 从SecurityContext获取当前用户名
        String username = getCurrentUsername();
        SysAdmin user = userService.getUserByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 清除密码信息
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 更新当前用户个人信息
     */
    @PutMapping("/profile")
    public Result<String> updateCurrentUserProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        String username = getCurrentUsername();
        userService.updateProfile(username, request);
        return Result.success("更新成功");
    }

    /**
     * 修改当前用户密码
     */
    @PutMapping("/password")
    public Result<String> changeCurrentUserPassword(@Valid @RequestBody PasswordChangeRequest request) {
        String username = getCurrentUsername();
        userService.changePassword(username, request);
        return Result.success("密码修改成功");
    }

    /**
     * 获取当前用户名
     */
    private String getCurrentUsername() {
        // 从Spring Security的SecurityContext中获取当前用户名
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}