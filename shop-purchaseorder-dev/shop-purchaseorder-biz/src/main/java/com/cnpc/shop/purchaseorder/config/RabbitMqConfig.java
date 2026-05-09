package com.cnpc.shop.purchaseorder.config;

import com.cnpc.shop.purchaseorder.constant.MqConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ配置类，实现异常消息延迟重试机制
 */
@Configuration
public class RabbitMqConfig {

    // ============= 主队列配置 =============

    /**
     * 元数据_订单表队列配置
     * 配置死信交换机和路由键指向重试队列
     */
    @Bean
    public Queue mainMeatOrderQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);          // 死信交换机指向重试交换机
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MAIN_MEAT_ORDER_KEY); // 死信路由键
        // 自定义参数
        args.put("originalRoutingKey", MqConstant.MAIN_MEAT_ORDER_KEY);
        return new Queue(MqConstant.MAIN_MEAT_ORDER_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_订单商品信息表队列配置
     */
    @Bean
    public Queue meatOrderGoodsQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_ORDER_GOODS_KEY);
        return new Queue(MqConstant.MEAT_ORDER_GOODS_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_订单的售后单表队列配置
     */
    @Bean
    public Queue meatAfterSalesOrderQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_AFTER_SALES_ORDER_KEY);
        return new Queue(MqConstant.MEAT_AFTER_SALES_ORDER_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_订单售后表_商品信息队列配置
     */
    @Bean
    public Queue meatAfterSalesOrderGoodsQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_AFTER_SALES_ORDER_GOODS_KEY);
        return new Queue(MqConstant.MEAT_AFTER_SALES_ORDER_GOODS_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_结算单信息表队列配置
     */
    @Bean
    public Queue mainMeatStatementQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MAIN_MEAT_STATEMENT_KEY);
        return new Queue(MqConstant.MAIN_MEAT_STATEMENT_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_结算单的发票信息表队列配置
     */
    @Bean
    public Queue meatStatementInvoiceQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_STATEMENT_INVOICE_KEY);
        return new Queue(MqConstant.MEAT_STATEMENT_INVOICE_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_结算单订单关联表队列配置
     */
    @Bean
    public Queue meatStatementOrderQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_STATEMENT_ORDER_KEY);
        return new Queue(MqConstant.MEAT_STATEMENT_ORDER_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_物流信息表队列配置
     */
    @Bean
    public Queue mainMeatLogisticsQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MAIN_MEAT_LOGISTICS_KEY);
        return new Queue(MqConstant.MAIN_MEAT_LOGISTICS_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_订单物流商品表队列配置
     */
    @Bean
    public Queue meatLogisticsGoodsQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_LOGISTICS_GOODS_KEY);
        return new Queue(MqConstant.MEAT_LOGISTICS_GOODS_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_物流签收信息表队列配置
     */
    @Bean
    public Queue meatLogisticsSignQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_LOGISTICS_SIGN_KEY);
        return new Queue(MqConstant.MEAT_LOGISTICS_SIGN_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_物流轨迹表队列配置
     */
    @Bean
    public Queue meatLogisticsTrackingQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_LOGISTICS_TRACKING_KEY);
        return new Queue(MqConstant.MEAT_LOGISTICS_TRACKING_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_订单核销表队列配置
     */
    @Bean
    public Queue meatVerificationQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_VERIFICATION_KEY);
        return new Queue(MqConstant.MEAT_VERIFICATION_QUEUE, true, false, false, args);
    }

    /**
     * 元数据_订单核销流水表队列配置
     */
    @Bean
    public Queue meatVerificationFlowQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-dead-letter-exchange", MqConstant.RETRY_EXCHANGE);
        args.put("x-dead-letter-routing-key", "retry." + MqConstant.MEAT_VERIFICATION_FLOW_KEY);
        return new Queue(MqConstant.MEAT_VERIFICATION_FLOW_QUEUE, true, false, false, args);
    }

    // ============= 交换机配置 =============

    /**
     * 电商元数据交换机
     */
    @Bean
    public DirectExchange shopMeatDataExchange() {
        return new DirectExchange(MqConstant.SHOP_MEAT_DATA_EXCHANGE, true, false);
    }

    /**
     * 死信交换机
     */
    @Bean
    public TopicExchange deadLetterExchange() {
        return new TopicExchange(MqConstant.DEAD_LETTER_EXCHANGE, true, false);
    }

    /**
     * 重试交换机(延迟队列交换机)
     */
    @Bean
    public TopicExchange retryExchange() {
        return new TopicExchange(MqConstant.RETRY_EXCHANGE, true, false);
    }

    // ============= 延迟队列配置 =============

    /**
     * 重试队列(延迟队列)配置
     * 设置5分钟(300000毫秒)的TTL
     * 死信交换机指向死信队列
     */
    @Bean
    public Queue retryQueue() {
        Map<String, Object> args = new HashMap<>(4);
        args.put("x-dead-letter-exchange", MqConstant.DEAD_LETTER_EXCHANGE);  // 延迟队列的死信交换机指向死信交换机
        args.put("x-dead-letter-routing-key", "dlq.retry");  // 新增：死信路由键
        args.put("x-message-ttl", 60000);                        // 1分钟TTL
//        args.put("x-message-ttl", 300000);                        // 5分钟TTL
        return new Queue(MqConstant.RETRY_QUEUE, true, false, false, args);
    }

    // ============= 死信队列配置 =============

    /**
     * 死信队列配置
     */
    @Bean
    public Queue deadLetterQueue() {
        return new Queue(MqConstant.DEAD_LETTER_QUEUE, true);
    }

    // ============= 绑定配置 =============

    /**
     * 主队列与交换机的绑定
     */
    @Bean
    public Binding mainMeatOrderBinding() {
        return BindingBuilder.bind(mainMeatOrderQueue()).to(shopMeatDataExchange()).with(MqConstant.MAIN_MEAT_ORDER_KEY);
    }

    @Bean
    public Binding meatOrderGoodsBinding() {
        return BindingBuilder.bind(meatOrderGoodsQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_ORDER_GOODS_KEY);
    }

    @Bean
    public Binding meatAfterSalesOrderBinding() {
        return BindingBuilder.bind(meatAfterSalesOrderQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_AFTER_SALES_ORDER_KEY);
    }

    @Bean
    public Binding meatAfterSalesOrderGoodsBinding() {
        return BindingBuilder.bind(meatAfterSalesOrderGoodsQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_AFTER_SALES_ORDER_GOODS_KEY);
    }

    @Bean
    public Binding mainMeatStatementBinding() {
        return BindingBuilder.bind(mainMeatStatementQueue()).to(shopMeatDataExchange()).with(MqConstant.MAIN_MEAT_STATEMENT_KEY);
    }

    @Bean
    public Binding meatStatementInvoiceBinding() {
        return BindingBuilder.bind(meatStatementInvoiceQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_STATEMENT_INVOICE_KEY);
    }

    @Bean
    public Binding meatStatementOrderBinding() {
        return BindingBuilder.bind(meatStatementOrderQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_STATEMENT_ORDER_KEY);
    }

    @Bean
    public Binding mainMeatLogisticsBinding() {
        return BindingBuilder.bind(mainMeatLogisticsQueue()).to(shopMeatDataExchange()).with(MqConstant.MAIN_MEAT_LOGISTICS_KEY);
    }

    @Bean
    public Binding meatLogisticsGoodsBinding() {
        return BindingBuilder.bind(meatLogisticsGoodsQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_LOGISTICS_GOODS_KEY);
    }

    @Bean
    public Binding meatLogisticsSignBinding() {
        return BindingBuilder.bind(meatLogisticsSignQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_LOGISTICS_SIGN_KEY);
    }

    @Bean
    public Binding meatLogisticsTrackingBinding() {
        return BindingBuilder.bind(meatLogisticsTrackingQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_LOGISTICS_TRACKING_KEY);
    }

    @Bean
    public Binding meatVerificationBinding() {
        return BindingBuilder.bind(meatVerificationQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_VERIFICATION_KEY);
    }

    @Bean
    public Binding meatVerificationFlowBinding() {
        return BindingBuilder.bind(meatVerificationFlowQueue()).to(shopMeatDataExchange()).with(MqConstant.MEAT_VERIFICATION_FLOW_KEY);
    }


    /**
     * 重试队列与重试交换机的绑定
     * 注意：这里使用动态路由键，需要与主队列的死信路由键对应
     */
    @Bean
    public Binding retryQueueBinding() {
        return BindingBuilder.bind(retryQueue()).to(retryExchange()).with("retry.#");
    }

    /**
     * 死信队列与死信交换机的绑定
     * 路由键需要与延迟队列的死信路由键对应
     */
    @Bean
    public Binding deadLetterQueueBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with("dlq.#");
    }
}