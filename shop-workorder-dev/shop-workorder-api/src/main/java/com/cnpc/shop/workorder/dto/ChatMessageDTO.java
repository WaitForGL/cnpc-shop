package com.cnpc.shop.workorder.dto;

import lombok.Data;

/**
 * @title: ChatMessageDTO
 * @Author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @Version 1.0
 */

@Data
public class ChatMessageDTO {
    /**
     * 接收者用户名（用于STOMP路由）
     */
    private String recipientUsername;

    /**
     * 信息内容
     */
    private String content;

    /**
     * 用户类型（1.客户 2.工程师）
     */
    private String senderType;

    /**
     * 消息类型（0.标识为已读消息，1.聊天消息，2.工单请求提交用户确认，3.工单用户确认已解决，4.工单用户确认未解决，5.投诉单专员确认诉求生效，6.投诉单专员关闭工单，确认不是投诉。10.投诉单客户确认已解决）
     */
    private String messageType;
}