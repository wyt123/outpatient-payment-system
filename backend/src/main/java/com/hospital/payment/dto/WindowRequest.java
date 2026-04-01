package com.hospital.payment.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Data
public class WindowRequest {
    
    @NotBlank(message = "窗口编号不能为空")
    private String windowCode;
    
    private String windowName;
    
    private String location;
    
    @NotBlank(message = "收费窗口IP地址不能为空")
    @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$", 
             message = "收费窗口IP地址格式不正确")
    private String cashierIpAddress;
    
    @NotBlank(message = "显示屏IP地址不能为空")
    @Pattern(regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$", 
             message = "显示屏IP地址格式不正确")
    private String displayIpAddress;
    
    private String remark;
}