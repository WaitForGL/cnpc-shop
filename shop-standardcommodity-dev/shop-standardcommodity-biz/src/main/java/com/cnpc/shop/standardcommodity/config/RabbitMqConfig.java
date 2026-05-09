package com.cnpc.shop.standardcommodity.config;

import com.cnpc.shop.standardcommodity.constant.MqConstant;
import org.springframework.amqp.core.*;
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
	 * 错误队列
	 * @return
	 */
	@Bean
	public Queue errorQueue(){
		Map<String, Object> args = new HashMap<>(2);
		args.put("x-queue-mode", "lazy");
		return QueueBuilder.durable(MqConstant.ERROR_QUEUE).withArguments(args).build();
	}

	/**
	 * 失败策略
	 * @param rabbitTemplate
	 * @return
	 */
	@Bean
	public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate){
		return new RepublishMessageRecoverer(rabbitTemplate, "", MqConstant.ERROR_QUEUE);
	}

	/**
	 * 注册短信队列
	 *
	 * @return 队列
	 */
	@Bean
	public Queue smsQueue(){
		return new Queue(MqConstant.SMS_QUEUE);
	}

	/**
	 * 注册站内信对列
	 *
	 * @return	对列
	 */
	@Bean
	public Queue mgsQueue(){
		return new Queue(MqConstant.MGS_QUEUE);
	}

	/**
	 * 注册交换机
	 *
	 * @return	交换机
	 */
	@Bean
	public TopicExchange topicExchange(){
		return new TopicExchange(MqConstant.SMS_EXCHANGE);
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
	 * 短信对列绑定交换机
	 *
	 * @return		Binding
	 */
	@Bean
	public Binding bindingExchangeSms(){
		return BindingBuilder.bind(smsQueue()).to(topicExchange()).with(MqConstant.SMS_MATCHING_RULE);
	}

	/**
	 * 站内信对列绑定交换机
	 *
	 * @return		Binding
	 */
	@Bean
	public Binding bindingExchangeMgs(){
		return BindingBuilder.bind(mgsQueue()).to(topicExchange()).with(MqConstant.MGS_MATCHING_RULE);
	}

	@Bean
	public Queue rpaQueryAgphaCodeQueue() {
		return new Queue(MqConstant.RPA_QUERY_ALPHA_QUEUE, true); // 第二个参数为 true 表示持久化
	}

}
