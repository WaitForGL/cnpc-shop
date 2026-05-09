package com.cnpc.shop.workorder.dto;

import lombok.Data;

/**
 * @title: ManualMessageRequest
 * @Author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @Version 1.0
 */
@Data
public class ManualMessageRequest {

    /**
     * 接收者用户名（如工程师或客户用户名）
     */
    private String recipientUsername;

    /**
     * 工单ID
     */
    private Long workOrderId;

    /**
     * 消息内容
     */
    private String messageContent;

    /**
     * 是否自动标记为已读（默认否）
     */
    private boolean markAsRead = false;

}