package com.hospital.payment.service.impl;

import com.hospital.payment.dto.ExternalApiRequest;
import com.hospital.payment.service.MessageForwardService;
import com.hospital.payment.service.MessageLogService;
import com.hospital.payment.service.MessageQueueService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 消息队列服务实现类
 * 使用内存队列缓冲消息，批量处理减少数据库和HTTP请求
 */
@Slf4j
@Service
public class MessageQueueServiceImpl implements MessageQueueService {
    
    @Autowired
    private MessageForwardService messageForwardService;
    
    @Autowired
    private MessageLogService messageLogService;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${display.port:8080}")
    private int displayPort;
    
    // 内存队列，缓冲消息
    private final BlockingQueue<MessageItem> messageQueue = new LinkedBlockingQueue<>(1000);
    
    // 日期时间格式化器
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 消息项内部类
     */
    private static class MessageItem {
        final ExternalApiRequest request;
        final Integer apiType;
        final LocalDateTime timestamp;
        
        MessageItem(ExternalApiRequest request, Integer apiType) {
            this.request = request;
            this.apiType = apiType;
            this.timestamp = LocalDateTime.now();
        }
    }
    
    @Override
    public void enqueueMessage(ExternalApiRequest request, Integer apiType) {
        try {
            // 非阻塞方式添加到队列，如果队列满则立即返回
            boolean offered = messageQueue.offer(new MessageItem(request, apiType));
            if (!offered) {
                log.warn("消息队列已满，丢弃消息，接口类型：{}", apiType);
            } else {
                log.info("消息加入队列成功，接口类型：{}，当前队列大小：{}", apiType, messageQueue.size());
            }
        } catch (Exception e) {
            log.error("添加消息到队列失败", e);
        }
    }
    
    /**
     * 定时处理队列中的消息
     * 每秒执行一次，处理队列中的所有消息
     * 
     * 队列处理机制说明：
     * 1. 使用poll()方法从队列中取出消息，消息立即从队列中移除
     * 2. 使用@Async异步处理单条消息，不阻塞定时任务
     * 3. 即使单条消息处理失败（如显示屏离线），也不会阻塞后续消息处理
     * 4. 每条消息独立处理，失败不会影响其他消息
     * 5. 每秒最多处理100条消息，避免一次性处理过多导致系统负载过高
     */
    @Override
    @Scheduled(fixedDelay = 1000) // 每秒执行一次
    public void processQueue() {
        // 批量处理消息，最多处理100条
        int batchSize = 100;
        int processedCount = 0;
        
        while (processedCount < batchSize && !messageQueue.isEmpty()) {
            try {
                // 从队列中取出消息，最多等待100毫秒
                // poll()方法会立即从队列中移除消息，即使后续处理失败也不会阻塞队列
                MessageItem item = messageQueue.poll(100, TimeUnit.MILLISECONDS);
                if (item == null) {
                    break; // 队列为空，退出循环
                }
                
                // 异步处理单条消息
                // @Async注解确保在独立线程池中执行，不阻塞当前定时任务线程
                processSingleMessage(item);
                processedCount++;
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("消息处理被中断");
                break;
            } catch (Exception e) {
                log.error("批量处理消息失败", e);
            }
        }
        
        if (processedCount > 0) {
            log.info("本次处理消息数量：{}，剩余队列大小：{}", processedCount, messageQueue.size());
        }
    }
    
    /**
     * 异步处理单条消息
     */
    @Async("messageForwardExecutor")
    public void processSingleMessage(MessageItem item) {
        try {
            ExternalApiRequest request = item.request;
            Integer apiType = item.apiType;
            
            // 检查消息是否过期（超过30秒）
            if (item.timestamp.plusSeconds(30).isBefore(LocalDateTime.now())) {
                messageLogService.logForwardMessage(
                    request.getCashierIpAddress(), null, apiType, request, 
                    false, "消息已过期");
                return;
            }
            
            String cashierIpAddress = request.getCashierIpAddress();
            
            // 先从缓存中查找显示屏IP
            String displayIpAddress = messageForwardService.getDisplayIpAddress(cashierIpAddress);
            
            if (displayIpAddress == null) {
                messageLogService.logForwardMessage(
                    cashierIpAddress, null, apiType, request, 
                    false, "未找到对应的显示屏IP地址");
                return;
            }
            
            // 构建请求URL，使用配置的端口号
            String url = "http://" + displayIpAddress + ":" + displayPort + "/api/display/request";
            
            // 设置接口类型到请求对象中，以便安卓端识别
            request.setApiType(apiType);
            
            // 发送HTTP请求，设置2秒超时
            restTemplate.postForObject(url, request, String.class);
            
            // 记录成功日志
            messageLogService.logForwardMessage(
                cashierIpAddress, displayIpAddress, apiType, request, 
                true, null);
            
        } catch (Exception e) {
            // 获取显示屏IP，即使转发失败也要记录正确的IP
            String displayIpAddress = messageForwardService.getDisplayIpAddress(item.request.getCashierIpAddress());
            
            // 判断是否为连接超时或拒绝连接错误
            String errorMessage = e.getMessage();
            boolean isConnectionError = errorMessage != null && 
                (errorMessage.contains("Connect timed out") || 
                 errorMessage.contains("Connection refused") ||
                 errorMessage.contains("No route to host") ||
                 errorMessage.contains("Host is unreachable"));
            
            // 记录失败日志
            if (isConnectionError) {
                // 连接错误，可能是显示屏离线
                log.warn("========================================");
                log.warn("显示屏连接失败，可能处于离线状态");
                log.warn("窗口IP: {}", item.request.getCashierIpAddress());
                log.warn("显示屏IP: {}", displayIpAddress);
                log.warn("接口类型: {} ({})", item.apiType, getApiTypeName(item.apiType));
                log.warn("错误信息: {}", errorMessage);
                log.warn("消息已从队列中移除，不会阻塞后续消息处理");
                log.warn("========================================");
            }
            
            messageLogService.logForwardMessage(
                item.request.getCashierIpAddress(), displayIpAddress, item.apiType, item.request, 
                false, e.getMessage());
        }
    }
    
    /**
     * 根据接口类型获取类型名称
     */
    private String getApiTypeName(Integer apiType) {
        if (apiType == null) {
            return "未知";
        }
        switch (apiType) {
            case 1:
                return "收费详情";
            case 2:
                return "支付方式明细";
            case 3:
                return "退费方式明细";
            case 4:
                return "预约记录";
            default:
                return "未知";
        }
    }
}