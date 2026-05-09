package com.cnpc.shop.workorder.enums;

import lombok.Getter;

/**
 * @title: ManualMessageRequest
 * @Author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @Version 1.0
 */
@Getter
public enum MessageTypeEnum {
    /**
     * 消息类型（0.标识为已读消息，1.聊天消息，2.工单请求提交用户确认，3.工单用户确认已解决，4.工单用户确认未解决，5.投诉单专员确认诉求生效，6.投诉单专员关闭工单，确认不是投诉。7.投诉单客户确认已解决）
     */
    READ_MESSAGE("0", "标识为已读消息"),
    CHAT_MESSAGE("1", "聊天消息"),
    QUESTION_USER_CONFIRMATION_MESSAGE("2", "问题工单请求提交用户确认"),
    QUESTION_RESOLVED("3", "问题工单用户确认已解决"),
    QUESTION_UNRESOLVED("4", "问题工单用户确认未解决"),
    COMPLAIN_TAKES_EFFECT("5", "投诉单专员确认诉求生效"),
    COMPLAIN_IS_NOT("6", "投诉单专员关闭工单，确认不是投诉"),
    COMPLAIN_RESOLVED("10", "投诉单客户确认已解决");

    private final String code;
    private final String desc;

    MessageTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code 得到对应的描述
     *
     * @param code
     * @return
     */
    public static String getDesByCode(String code) {
        String result = null;
        for (MessageTypeEnum value : MessageTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                result = value.getDesc();
                break;
            }
        }
        return result;
    }

    /**
     * 根据描述 得到对应的code
     *
     * @param desc
     * @return
     */
    public static String getCodeByDes(String desc) {
        String result = null;
        for (MessageTypeEnum value : MessageTypeEnum.values()) {
            if (value.getDesc().equals(desc)) {
                result = value.getCode();
                break;
            }
        }
        return result;
    }

    /**
     * 根据code 得到枚举
     *
     * @param code
     * @return
     */
    public static MessageTypeEnum getEnumByCode(String code) {
        if (code == null) {
            return null;
        }
        for (MessageTypeEnum trans : values()) {
            if (trans.getCode().equals(code)) {
                return trans;
            }
        }
        return null;
    }
}