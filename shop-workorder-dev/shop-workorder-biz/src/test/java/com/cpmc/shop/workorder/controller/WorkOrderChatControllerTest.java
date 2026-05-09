package com.cpmc.shop.workorder.controller;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.test.annotation.WithMockOAuth2User;
import com.cnpc.shop.workorder.dto.ManualMessageRequest;
import com.cnpc.shop.workorder.enums.MessageTypeEnum;
import com.cnpc.shop.workorder.entity.WorkOrderChatRecord;
import com.cnpc.shop.workorder.enums.ReadStatusEnum;
import com.cnpc.shop.workorder.service.WorkOrderChatService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

/**
 * @title: WorkOrderChatControllerTest
 * @Author: wangyangyang
 * @Data: 2025/4/29 10:12
 * @Version 1.0
 */
@Slf4j
@RequiredArgsConstructor
public class WorkOrderChatControllerTest {

    private final SimpMessagingTemplate messagingTemplate;

    private final WorkOrderChatService chatService;

    /**
     * Spring MVC 测试支持的主要入口点
     */
    private MockMvc mockMvc;

    /**
     * web应用上下文
     */
    @Autowired
    private WebApplicationContext applicationContext;

    /**
     * 表示应在当前类中的每个@Test方法之前执行
     */
    @BeforeEach
    public void setUp() {
        //初始化,从应用上下文中构建MockMvc
        this.mockMvc = MockMvcBuilders.webAppContextSetup(applicationContext).build();
    }

    ///**
    // *
    // */
    //@Test
    //@SneakyThrows
    //@WithMockOAuth2User(username = "admin", password = "test@123456QQ")
    //public R<Boolean> getFolderPage(ManualMessageRequest request) {
//        try {
//            // 校验参数
//            if (StringUtils.isEmpty(request.getRecipientUsername())) {
//                return R.failed("接收者用户名不能为空");
//            }
//            if (request.getWorkOrderId() == null) {
//                return R.failed("工单ID不能为空");
//            }
//
//            // 构建消息实体（与用户发送消息逻辑一致）
//            WorkOrderChatRecord chatMessage = WorkOrderChatRecord.builder()
//                    .workOrderId(request.getWorkOrderId())
//                    // 假设管理员用户ID固定或从认证获取
//                    .sender("admin")
//                    .recipient(request.getRecipientUsername())
//                    // 新增管理员类型枚举
//                    .senderType(String.valueOf(1))
//                    .message(request.getMessageContent())
//                    // 默认文本消息
////                    .messageType(String.valueOf(MessageTypeEnum.TEXT.getCode()))
//                    .sendTime(LocalDateTime.now())
//                    .isRead(String.valueOf(ReadStatusEnum.UNREAD.getCode()))
//                    .build();
//            // 手动推送消息给用户
//            boolean isOnline = chatService.isUserOnline(request.getRecipientUsername());
//            if (isOnline) {
//                // 发送到用户专属队列（/user/queue/{workOrderId}）
//                messagingTemplate.convertAndSendToUser(
//                        request.getRecipientUsername(),
//                        "/queue/workorder/" + request.getWorkOrderId(),
//                        chatMessage
//                );
//                messagingTemplate.convertAndSendToUser(
//                        "admin",
//                        "/queue/workorder/updateWorkOrderFlag",
//                        "admin"
//                );
//
//                log.info("发送成功！");
//            } else {
//            }
//
//            return R.ok(true, "消息推送成功");
//        } catch (Exception e) {
//            log.error("手动推送消息失败：{}", e.getMessage());
//            return R.failed("消息推送失败");
//        }
//    }

    //}
}
