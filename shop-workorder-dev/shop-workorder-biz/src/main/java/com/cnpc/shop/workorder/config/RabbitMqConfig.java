package com.cnpc.shop.workorder.config;

import com.cnpc.shop.workorder.constant.MqConstant;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: RabbitMqConfig
 * @author: zjw
 * @date: 2023/2/15
 * @Description: mq配置
 */
@Configuration
public class RabbitMqConfig {



    /**
     * 注册内部消息队列
     *
     * @return 队列
     */
    @Bean
    public Queue siteQueue(){
        return new Queue(MqConstant.MGS_QUEUE);
    }

    /**
     * 注册短信队列
     *
     * @return 队列
     */
    @Bean
    public Queue smsQueue(){
        // 短信队列
        return new Queue(MqConstant.SMS_QUEUE);
    }

    /**
     * 错误队列
     *
     * @return  Queue
     */
    @Bean
    public Queue errorQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-queue-mode", "lazy");
        return QueueBuilder.durable(MqConstant.ERROR_QUEUE).withArguments(args).build();
    }

    /**
     * 注册mq操作工具
     * @return RabbitTemplate
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory){
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        return rabbitTemplate;
    }

    /**
     * 失败策略
     *
     * @param rabbitTemplate    操作工具
     * @return                  Message
     */
    @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate) {
        return new RepublishMessageRecoverer(rabbitTemplate, "", MqConstant.ERROR_QUEUE);
    }
}