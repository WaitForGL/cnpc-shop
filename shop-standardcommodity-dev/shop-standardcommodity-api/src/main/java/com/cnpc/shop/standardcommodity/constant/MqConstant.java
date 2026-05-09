package com.cnpc.shop.standardcommodity.constant;

public interface MqConstant {

    /**
     * 非生产物资电商业务交换机
     */
    String CNPC_SHOP_BUSINESS_EXCHANGE = "cnpc_shop_business_exchange";

    /**
     * 商品发布路由键
     */
    String PRODUCT_RELEASE_ROUTING_KEY = "product_release";

    /**
     * 商品发布队列
     */
    String PRODUCT_RELEASE_QUEUE = "product_release";

    /**
     * 错误队列
     */
    String ERROR_QUEUE = "third_party_error_queue";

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
     * 系统来源(发送系统1、电商运营系统)
     */
    String SEND_SYS = "1";

    /**
     * 提示组长单位开始评审短信模板
     */
    String START_REVIEW_TEMPLATE_CODE = "2966608";

    /**
     * 系统code key
     */
    String SYSTEM_CODE_KEY = "mobile";

    /**
     * 短信队列名称
     */
    String RPA_QUERY_ALPHA_QUEUE = "rpa_query_alpha_queue";
}