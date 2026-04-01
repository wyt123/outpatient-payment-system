package com.hospital.payment.dto;

import lombok.Data;

@Data
public class WindowQueryRequest {
    
    private String windowCode;
    
    private String windowName;
    
    private String location;
    
    private String cashierIpAddress;
    
    private String displayIpAddress;
    
    private Integer onlineStatus;
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 10;
}