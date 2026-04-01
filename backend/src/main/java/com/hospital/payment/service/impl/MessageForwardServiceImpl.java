package com.hospital.payment.service.impl;

import com.hospital.payment.dto.ExternalApiRequest;
import com.hospital.payment.entity.Window;
import com.hospital.payment.mapper.WindowMapper;
import com.hospital.payment.service.MessageForwardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 消息转发服务实现类
 */
@Slf4j
@Service
public class MessageForwardServiceImpl implements MessageForwardService {
    
    @Autowired
    private WindowMapper windowMapper;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Override
    public String getDisplayIpAddress(String cashierIpAddress) {
        try {
            // 根据窗口IP地址查询窗口信息
            Window window = windowMapper.selectByCashierIpAddress(cashierIpAddress);
            if (window != null && window.getDisplayIpAddress() != null) {
                return window.getDisplayIpAddress();
            }
            log.warn("未找到窗口IP {} 对应的显示屏IP", cashierIpAddress);
            return null;
        } catch (Exception e) {
            log.error("查询显示屏IP失败", e);
            return null;
        }
    }
    
    @Override
    public boolean forwardMessage(String displayIpAddress, String message) {
        try {
            // 构建请求URL
            String url = "http://" + displayIpAddress + "/api/display/message";
            
            // 构建请求体
            MessageRequest request = new MessageRequest();
            request.setMessage(message);
            request.setTimestamp(System.currentTimeMillis());
            
            // 发送HTTP请求
            restTemplate.postForObject(url, request, String.class);
            
            log.info("消息转发成功，显示屏IP：{}，消息：{}", displayIpAddress, message);
            return true;
        } catch (Exception e) {
            log.error("消息转发失败，显示屏IP：{}，消息：{}", displayIpAddress, message, e);
            return false;
        }
    }
    
    @Override
    public boolean forwardMessageByCashierIp(String cashierIpAddress, String message) {
        String displayIpAddress = getDisplayIpAddress(cashierIpAddress);
        if (displayIpAddress == null) {
            log.error("无法获取显示屏IP，消息转发失败");
            return false;
        }
        return forwardMessage(displayIpAddress, message);
    }
    
    @Override
    @Async("messageForwardExecutor")
    public void asyncForwardRequest(ExternalApiRequest request, Integer apiType) {
        // 简化实现：只记录日志，实际转发由MessageQueueService处理
        log.info("消息转发请求已接收，接口类型：{}", apiType);
    }
    
    /**
     * 消息请求内部类
     */
    public static class MessageRequest {
        private String message;
        private Long timestamp;
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
        
        public Long getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(Long timestamp) {
            this.timestamp = timestamp;
        }
    }
}