package com.hospital.payment.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
public class ExternalApiRequest {
    
    /**
     * 收费员编码
     */
    @NotBlank(message = "收费员编码不能为空")
    private String cashierCode;
    
    /**
     * 患者姓名
     */
    @NotBlank(message = "患者姓名不能为空")
    private String patientName;
    
    /**
     * 总金额（单位：元）
     * 对于预约记录接口，此字段可选
     */
    private Double totalAmount;
    
    /**
     * 详情信息（JSON格式字符串）
     * 收费详情：包含药品清单、数量、单价等
     * 支付方式明细：包含各支付方式的金额
     * 退费信息明细：包含退费原因、退费项目等
     * 预约记录：包含预约详情信息
     */
    @NotBlank(message = "详情信息不能为空")
    private String detailInfo;
    
    /**
     * 收费窗口IP地址
     */
    @NotBlank(message = "收费窗口IP地址不能为空")
    private String cashierIpAddress;
    
    /**
     * 接口类型
     * 1: 收费详情
     * 2: 支付方式明细
     * 3: 退费方式明细
     * 4: 预约记录
     */
    private Integer apiType;
    
    /**
     * 收费项目内部类
     * 用于收费详情接口的detailInfo字段
     */
    @Data
    public static class PaymentItem {
        private String ItmDesc;  // 项目描述
        private String Qty;      // 数量
        private String Price;    // 单价
        private String Amount;   // 金额
    }
    
    /**
     * 收费详情内部类
     * 用于收费详情接口的detailInfo字段
     */
    @Data
    public static class PaymentDetail {
        private List<PaymentItem> Detail;
        private String errorMessage; // 错误信息
    }
    
    /**
     * 支付方式信息内部类
     * 用于支付方式和退费方式接口的detailInfo字段
     */
    @Data
    public static class PaymentMethodInfo {
        private Double YbPayment;    // 医保支付/退款
        private Double TcPayment;    // 统筹支付/退款
        private Double WxPayment;    // 微信支付/退款
        private Double ZfbPayment;   // 支付宝支付/退款
        private Double YhkPayment;   // 银行卡支付/退款
        private Double XjPayment;    // 现金支付/退款
        private String errorMessage; // 错误信息
    }
}