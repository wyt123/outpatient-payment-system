package com.hospital.payment.service;

import com.hospital.payment.dto.ExternalApiRequest;

/**
 * 消息转发服务接口
 */
public interface MessageForwardService {
    
    /**
     * 根据收费窗口IP地址获取显示屏IP地址
     * @param cashierIpAddress 收费窗口IP地址
     * @return 显示屏IP地址，如果未找到则返回null
     */
    String getDisplayIpAddress(String cashierIpAddress);
    
    /**
     * 转发消息到指定的显示屏
     * @param displayIpAddress 显示屏IP地址
     * @param message 要转发的消息
     * @return 转发是否成功
     */
    boolean forwardMessage(String displayIpAddress, String message);
    
    /**
     * 根据收费窗口IP地址转发消息
     * @param cashierIpAddress 收费窗口IP地址
     * @param message 要转发的消息
     * @return 转发是否成功
     */
    boolean forwardMessageByCashierIp(String cashierIpAddress, String message);
    
    /**
     * 异步转发完整请求到显示屏
     * @param request 完整的请求对象
     * @param apiType 接口类型（1：收费详情，2：支付方式，3：退费方式，4：预约记录）
     */
    void asyncForwardRequest(ExternalApiRequest request, Integer apiType);
}