package com.cnpc.shop.purchaseorder.handler;

import com.alibaba.fastjson.JSON;
import com.cnpc.shop.purchaseorder.config.RabbitMqConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class BatchSendMqMessageHandler {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 消息缓冲区，使用线程安全的集合
    private final ConcurrentLinkedQueue<Map<String, Object>> messageBuffer = new ConcurrentLinkedQueue<>();

    // 缓冲区大小阈值
    private static final int BATCH_SIZE = 10;

    // 时间窗口（毫秒）
    private static final long TIME_WINDOW = 10000;

    // 上次发送时间
    private volatile long lastSendTime = System.currentTimeMillis();

    // 定时任务执行器
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @PostConstruct
    public void init() {
        // 启动定时任务，每 1 秒检查一次是否需要发送消息
        scheduler.scheduleAtFixedRate(this::checkAndSend, 1, 1, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void destroy() {
        // 应用关闭时发送剩余消息
        sendBufferedMessages();
        scheduler.shutdown();
    }

    /**
     * 添加消息到缓冲区，并检查是否需要发送
     */
    public synchronized void addMessage(Map<String, Object> data) {
        // 添加到缓冲区
        messageBuffer.offer(data);

        // 检查是否达到批量大小阈值
        if (messageBuffer.size() >= BATCH_SIZE) {
            sendBufferedMessages();
        }
    }

    /**
     * 检查是否需要发送消息（基于时间窗口）
     */
    private synchronized void checkAndSend() {
        long currentTime = System.currentTimeMillis();

        // 如果缓冲区不为空且超过时间窗口，发送消息
        if (!messageBuffer.isEmpty() && (currentTime - lastSendTime) >= TIME_WINDOW) {
            sendBufferedMessages();
        }
    }

    /**
     * 发送缓冲区中的所有消息
     */
    private synchronized void sendBufferedMessages() {
        if (messageBuffer.isEmpty()) {
            return;
        }

        List<Map<String, Object>> messagesToSend = new ArrayList<>();
        try {
            // 收集当前缓冲区中的所有消息
            Map<String, Object> message;
            while ((message = messageBuffer.poll()) != null) {
                messagesToSend.add(message);
            }

            if (!messagesToSend.isEmpty()) {
                // 批量发送消息
//                rabbitTemplate.convertAndSend(
//                        RabbitMqConfig.SHOP_ALL_PLATFORM_EXCHANGE,
//                        RabbitMqConfig.DATABASE_SYNC_ROUTING_KEY,
//                        JSON.toJSONString(messagesToSend));

                log.info("批量发送 {} 条消息", messagesToSend.size());
                lastSendTime = System.currentTimeMillis();
            }
        } catch (Exception e) {
            // 发送失败，将消息重新放回缓冲区
            log.error("批量发送消息失败", e);
            messageBuffer.addAll(messagesToSend);
        }
    }
}
