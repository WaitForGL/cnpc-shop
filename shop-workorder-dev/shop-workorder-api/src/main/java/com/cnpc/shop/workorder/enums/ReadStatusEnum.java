package com.cnpc.shop.workorder.enums;

import lombok.Getter;

/**
 * @title: ManualMessageRequest
 * @author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @version 1.0
 */
@Getter
public enum ReadStatusEnum {
    /**
     * 消息状态
     */
    READ(1, "已读"),
    UNREAD(2, "未读");

    private final Integer code;
    private final String desc;

    ReadStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() { return code; }
    public String getDesc() { return desc; }
}