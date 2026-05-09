package com.cnpc.shop.workorder.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;


/**
 * @author wangyangyang
 * ClassName:WebSocketEventListener.java
 * date:2025-04-29 10:28
 * Description:  扩展配置
 */
@Component
@Slf4j
public class WebSocketEventListener {

    /**
     * 处理用户断开连接事件
     * @param event 会话断开连接事件
     */
    @EventListener
    public void handleDisconnectEvent(SessionDisconnectEvent event) {
        try {
            // 包装消息以获取 Stomp 头部信息
            StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
            // 获取用户名
            String user = getUsername(accessor);
            // 获取会话 ID
            String sessionId = accessor.getSessionId();
            // 记录用户断开连接日志
            log.info("用户断开连接: {}, Session ID: {}", user, sessionId);
            // 清理安全上下文或其他资源
            SecurityContextHolder.clearContext();
        } catch (Exception e) {
            // 记录异常信息，方便排查问题
            log.error("处理用户断开连接事件时发生异常", e);
        }
    }

    /**
     * 从 StompHeaderAccessor 中获取用户名
     * 如果用户为空，则返回 "未知用户"
     * @param accessor Stomp 头部访问器
     * @return 用户名或 "未知用户"
     */
    private String getUsername(StompHeaderAccessor accessor) {
        Principal user = accessor.getUser();
        if (user == null) {
            // 记录获取用户名为 null 的日志
            log.debug("从 StompHeaderAccessor 中获取的用户为 null");
            return "未知用户";
        }
        return user.getName();
    }
}