package com.hospital.payment.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AppointmentQueryRequest {
    private Integer pageNum = 1;
    
    private Integer pageSize = 20;
    
    private String orderBy = "appointment_time";
    
    private String orderDirection = "desc";
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    private String windowCode;
    
    private String cashierCode;
    
    private String patientName;
    
    private String ids;
}