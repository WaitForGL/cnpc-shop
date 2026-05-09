package com.cnpc.shop.purchaseorder.constant;

public interface MqConstant {
    // 电商元数据交换机
    String SHOP_MEAT_DATA_EXCHANGE = "shop.meat.data.exchange";

    // 元数据_订单表相关配置
    String MAIN_MEAT_ORDER_KEY = "main.meat.order.key";
    String MAIN_MEAT_ORDER_QUEUE = "main.meat.order.queue";

    // 元数据_订单商品信息表相关配置
    String MEAT_ORDER_GOODS_KEY = "main.meat.order.goods.key";
    String MEAT_ORDER_GOODS_QUEUE = "main.meat.order.goods.queue";

    // 元数据_订单的售后单表相关配置
    String MEAT_AFTER_SALES_ORDER_KEY = "main.meat.after.sales.order.key";
    String MEAT_AFTER_SALES_ORDER_QUEUE = "main.meat.after.sales.order.queue";

    // 元数据_订单售后表_商品信息相关配置
    String MEAT_AFTER_SALES_ORDER_GOODS_KEY = "main.meat.after.sales.order.goods.key";
    String MEAT_AFTER_SALES_ORDER_GOODS_QUEUE = "main.meat.after.sales.order.goods.queue";

    // 元数据_结算单信息表相关配置
    String MAIN_MEAT_STATEMENT_KEY = "main.meat.statement.key";
    String MAIN_MEAT_STATEMENT_QUEUE = "main.meat.statement.queue";

    // 元数据_结算单的发票信息表相关配置
    String MEAT_STATEMENT_INVOICE_KEY = "main.meat.statement.invoice.key";
    String MEAT_STATEMENT_INVOICE_QUEUE = "main.meat.statement.invoice.queue";

    // 元数据_结算单订单关联表相关配置
    String MEAT_STATEMENT_ORDER_KEY = "main.meat.statement.order.key";
    String MEAT_STATEMENT_ORDER_QUEUE = "main.meat.statement.order.queue";

    // 元数据_物流信息表相关配置
    String MAIN_MEAT_LOGISTICS_KEY = "main.meat.logistics.key";
    String MAIN_MEAT_LOGISTICS_QUEUE = "main.meat.logistics.queue";

    // 元数据_订单物流商品表相关配置
    String MEAT_LOGISTICS_GOODS_KEY = "main.meat.logistics.goods.key";
    String MEAT_LOGISTICS_GOODS_QUEUE = "main.meat.logistics.goods.queue";

    // 元数据_物流签收信息表相关配置
    String MEAT_LOGISTICS_SIGN_KEY = "main.meat.logistics.sign.key";
    String MEAT_LOGISTICS_SIGN_QUEUE = "main.meat.logistics.sign.queue";

    // 元数据_物流轨迹表相关配置
    String MEAT_LOGISTICS_TRACKING_KEY = "main.meat.logistics.tracking.key";
    String MEAT_LOGISTICS_TRACKING_QUEUE = "main.meat.logistics.tracking.queue";

    // 元数据_订单核销表相关配置
    String MEAT_VERIFICATION_KEY = "main.meat.verification.key";
    String MEAT_VERIFICATION_QUEUE = "main.meat.verification.queue";

    // 元数据_订单核销流水表相关配置
    String MEAT_VERIFICATION_FLOW_KEY = "main.meat.verification.flow.key";
    String MEAT_VERIFICATION_FLOW_QUEUE = "main.meat.verification.flow.queue";

    // 死信交换机
    String DEAD_LETTER_EXCHANGE = "shop.meat.dlx.exchange";
    // 死信队列
    String DEAD_LETTER_QUEUE = "shop.meat.dlq.queue";
    // 重试交换机
    String RETRY_EXCHANGE = "shop.meat.retry.exchange";
    // 重试队列(延迟队列)
    String RETRY_QUEUE = "shop.meat.retry.queue";
}