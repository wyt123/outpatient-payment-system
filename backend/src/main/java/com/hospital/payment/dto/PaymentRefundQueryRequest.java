package com.hospital.payment.dto;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PaymentRefundQueryRequest {
    
    /**
     * 记录ID列表（用于导出指定记录）
     */
    private List<Long> ids;
    
    /**
     * 窗口编号（精确匹配）
     */
    private String windowCode;
    
    /**
     * 收费员编号（精确匹配）
     */
    private String cashierCode;
    
    /**
     * 患者姓名（模糊匹配）
     */
    private String patientName;
    
    /**
     * 开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    
    /**
     * 信息类型：1-收费详情，2-支付方式明细，3-退费信息明细
     */
    private Integer type;
    
    /**
     * 页码
     */
    @Min(value = 1, message = "页码最小值为1")
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小最小值为1")
    private Integer pageSize = 20;
}