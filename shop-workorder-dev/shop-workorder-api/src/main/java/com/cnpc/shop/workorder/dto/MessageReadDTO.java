package com.cnpc.shop.workorder.dto;

import lombok.Data;

import java.util.List;

/**
 * @title: ManualMessageRequest
 * @Author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @Version 1.0
 */
@Data
public class MessageReadDTO {

    /**
     * 已读消息ID列表
     */
    private List<Long> messageIds;
}