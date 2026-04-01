package com.hospital.payment.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Data
public class Window {
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 窗口编号
     */
    private String windowCode;
    
    /**
     * 窗口名称
     */
    private String windowName;
    
    /**
     * 窗口位置
     */
    private String location;
    
    /**
     * 收费窗口IP地址
     */
    private String cashierIpAddress;
    
    /**
     * 显示屏IP地址
     */
    private String displayIpAddress;
    
    /**
     * 窗口在线状态（0：离线，1：在线）
     */
    private Integer onlineStatus;
    
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    /**
     * 创建人
     */
    private String createBy;
    
    /**
     * 更新人
     */
    private String updateBy;
    
    /**
     * 备注
     */
    private String remark;
}