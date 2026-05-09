package com.cnpc.shop.thirdparty.config;

import com.cnpc.shop.thirdparty.api.constant.MqConstant;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.backoff.BackOffPolicy;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.backoff.FixedBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;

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


    @Autowired
    private SimpleRabbitListenerContainerFactoryConfigurer configurer;

    /**
     * 错误队列
     *
     * @return
     */
    @Bean
    public Queue errorQueue() {
        Map<String, Object> args = new HashMap<>(2);
        args.put("x-queue-mode", "lazy");
        return QueueBuilder.durable(MqConstant.ERROR_QUEUE).withArguments(args).build();
    }

    /**
     * 失败策略
     *
     * @param rabbitTemplate
     * @return
     */
    @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate) {
        return new RepublishMessageRecoverer(rabbitTemplate, "", MqConstant.ERROR_QUEUE);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            @Value("${spring.rabbitmq.listener.simple.receive-timeout}") long receiveTimeout,
            @Value("${spring.rabbitmq.listener.simple.consumer-batch-enabled}") boolean consumerBatchEnabled,
            @Value("${spring.rabbitmq.listener.simple.batch-listener}") boolean batchListener,
            @Value("${spring.rabbitmq.listener.simple.retry.enabled}") boolean retryEnabled,
            @Value("${spring.rabbitmq.listener.simple.retry.initial-interval}") long initialInterval,
            @Value("${spring.rabbitmq.listener.simple.retry.multiplier}") double multiplier,
            @Value("${spring.rabbitmq.listener.simple.retry.max-attempts}") int maxAttempts) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        // 先加载Nacos配置
        configurer.configure(factory, connectionFactory);
        // 覆盖需要自定义的项
        factory.setBatchListener(batchListener);
        factory.setConsumerBatchEnabled(consumerBatchEnabled);
        factory.setReceiveTimeout(receiveTimeout);
        if (retryEnabled) {
            RetryTemplate retryTemplate = new RetryTemplate();
            // 根据multiplier动态选择BackOff策略
            BackOffPolicy backOffPolicy = (multiplier == 1.0) ?
                    new FixedBackOffPolicy() {{
                        setBackOffPeriod(initialInterval);
                    }} :
                    new ExponentialBackOffPolicy() {{
                        setInitialInterval(initialInterval);
                        setMultiplier(multiplier);
                    }};
            retryTemplate.setBackOffPolicy(backOffPolicy);
            retryTemplate.setRetryPolicy(new SimpleRetryPolicy(maxAttempts));
            factory.setRetryTemplate(retryTemplate);
        }
        return factory;
    }
}