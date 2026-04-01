package com.hospital.payment.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Appointment {
    private Long id;
    
    private String cashierCode;
    
    private String patientName;
    
    private String windowCode;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime appointmentTime;
    
    private String detailInfo;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    private String createBy;
    
    private String updateBy;
    
    private String remark;
    
    /**
     * 收费窗口IP地址
     */
    private String cashierIpAddress;
    
    /**
     * 显示屏IP地址
     */
    private String displayIpAddress;
}