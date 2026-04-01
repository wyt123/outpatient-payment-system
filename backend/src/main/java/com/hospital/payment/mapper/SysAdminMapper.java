package com.hospital.payment.mapper;

import com.hospital.payment.dto.UserQueryRequest;
import com.hospital.payment.entity.SysAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysAdminMapper {
    
    /**
     * 根据用户名查询管理员
     */
    SysAdmin selectByUsername(@Param("username") String username);
    
    /**
     * 根据ID查询管理员
     */
    SysAdmin selectById(@Param("id") Long id);
    
    /**
     * 根据查询条件分页查询管理员列表
     */
    List<SysAdmin> selectByQuery(UserQueryRequest request);
    
    /**
     * 插入管理员
     */
    int insert(SysAdmin admin);
    
    /**
     * 根据ID更新管理员
     */
    int updateById(SysAdmin admin);
    
    /**
     * 根据ID删除管理员
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 更新管理员登录信息
     */
    int updateLoginInfo(SysAdmin admin);
    
    /**
     * 重置登录失败次数
     */
    int resetLoginFailCount(@Param("username") String username);
    
    /**
     * 增加登录失败次数
     */
    int increaseLoginFailCount(@Param("username") String username);
    
    /**
     * 锁定账户
     */
    int lockAccount(@Param("username") String username, @Param("lockTime") java.time.LocalDateTime lockTime);
}