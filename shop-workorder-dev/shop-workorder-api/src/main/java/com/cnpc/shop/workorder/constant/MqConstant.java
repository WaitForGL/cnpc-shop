package com.cnpc.shop.workorder.constant;

/**
 * @title: ManualMessageRequest
 * @Author: liu2Yuan
 * @Data: 2023/5/25 16:55
 * @Version 1.0
 */
public interface MqConstant {

    /**
     * 工单业务交换机
     */
    String CNPC_SHOP_WORK_ORDER_EXCHANGE = "cnpc_shop_work_order_exchange";

    /**
     * 聊天消息路由键
     */
    String CHAT_MESSAGE_ROUTING_KEY = "chat_message";

    /**
     * 聊天消息队列
     */
    String CHAT_MESSAGE_QUEUE = "chat_message_queue";

    /**
     * 错误队列
     */
    String ERROR_QUEUE = "work_order_error_queue";

    /**
     * 短信队列名称
     */
    String SMS_QUEUE = "sms_shop_code_queue";

    /**
     * 内部消息通知
     */
    String MGS_QUEUE = "site_shop_code_queue";

    /**
     * 消息交换机名称
     */
    String SMS_EXCHANGE = "shop-msg-exchange";

    /**
     * 短信发送key
     */
    String SMS_SEND_KEY = "sms";

    /**
     * 站内信发送key
     */
    String MGS_SEND_KEY = "mgs";

    /**
     * 短信队列绑定交换机规则
     */
    String SMS_MATCHING_RULE = "#.sms.#";

    /**
     * 邮件队列绑定交换机规则
     */
    String MGS_MATCHING_RULE = "#.mgs.#";

    /**
     * 系统来源(发送系统1、电商运营系统 2.工单问题 3投诉建议)
     */
    String SEND_SYS_PROBLEM = "2";

    /**
     * 系统来源(发送系统1、电商运营系统 2.工单问题 3投诉建议)
     */
    String SEND_SYS_FEEDBACK = "3";

    /**
     * 提示组长单位开始评审短信模板
     */
    String START_REVIEW_TEMPLATE_CODE = "2966608";

    /**
     * 系统code key
     */
    String SYSTEM_CODE_KEY = "mobile";
}