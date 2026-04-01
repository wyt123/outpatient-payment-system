package com.hospital.payment.entity;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Data
public class PaymentRefund {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 收费员编号
     */
    private String cashierCode;
    
    /**
     * 患者姓名
     */
    private String patientName;
    
    /**
     * 窗口编号
     */
    private String windowCode;
    
    /**
     * 类型：1-收费详情，2-支付方式明细，3-退费信息明细
     */
    private Integer type;
    
    /**
     * 总金额（单位：元）
     */
    private Double totalAmount;
    
    /**
     * 详情信息（JSON格式存储）
     * 收费详情：包含药品清单、数量、单价等
     * 支付方式明细：包含各支付方式的金额
     * 退费信息明细：包含退费原因、退费项目等
     */
    private String detailInfo;
    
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
    
    /**
     * 收费窗口IP地址
     */
    private String cashierIpAddress;
    
    /**
     * 显示屏IP地址
     */
    private String displayIpAddress;
}