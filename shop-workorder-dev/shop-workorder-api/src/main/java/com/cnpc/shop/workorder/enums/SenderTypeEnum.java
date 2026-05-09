package com.cnpc.shop.workorder.enums;

import lombok.Getter;

/**
 * @title: ManualMessageRequest
 * @author: liu2Yuan
 * @data: 2023/5/25 16:55
 * @version 1.0
 */
@Getter
public enum SenderTypeEnum {
    /**
     * 用户类型
     */
    CUSTOMER(1, "客户"),
    ENGINEER(2, "工程师");

    private final Integer code;
    private final String desc;

    SenderTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() { return code; }
    public String getDesc() { return desc; }
}