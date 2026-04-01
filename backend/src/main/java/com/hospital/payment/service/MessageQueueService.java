package com.hospital.payment.service;

import com.hospital.payment.dto.ExternalApiRequest;

/**
 * 消息队列服务接口
 */
public interface MessageQueueService {
    
    /**
     * 将消息加入队列
     * @param request 请求对象
     * @param apiType 接口类型
     */
    void enqueueMessage(ExternalApiRequest request, Integer apiType);
    
    /**
     * 处理队列中的消息
     */
    void processQueue();
}