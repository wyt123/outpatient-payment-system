package com.hospital.payment.service;

/**
 * 消息转发日志服务接口
 */
public interface MessageLogService {
    
    /**
     * 记录消息转发日志
     * @param cashierIpAddress 收费窗口IP地址
     * @param displayIpAddress 显示屏IP地址
     * @param apiType 接口类型
     * @param request 请求对象
     * @param success 是否成功
     * @param errorMessage 错误信息（如果有）
     */
    void logForwardMessage(String cashierIpAddress, String displayIpAddress, 
                          Integer apiType, Object request, boolean success, String errorMessage);
}