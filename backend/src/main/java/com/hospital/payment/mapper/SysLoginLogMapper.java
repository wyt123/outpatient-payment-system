package com.hospital.payment.mapper;

import com.hospital.payment.entity.SysLoginLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysLoginLogMapper {
    
    /**
     * 插入登录日志
     */
    int insert(SysLoginLog loginLog);
    
    /**
     * 查询登录日志列表
     */
    List<SysLoginLog> selectList(@Param("username") String username, 
                                @Param("status") Integer status,
                                @Param("beginTime") java.time.LocalDateTime beginTime,
                                @Param("endTime") java.time.LocalDateTime endTime);
}