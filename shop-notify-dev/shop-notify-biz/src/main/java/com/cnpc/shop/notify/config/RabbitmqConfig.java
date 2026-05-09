package com.cnpc.shop.notify.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author wuzhenyong
 * ClassName:RabbitmqConfig.java
 * date:2021-04-23 15:24
 * Description: 配置类
 */
@Configuration
@Slf4j
@AllArgsConstructor
public class RabbitmqConfig {
	private final ConnectionFactory connectionFactory;
	@Bean
	public RabbitTemplate rabbitTemplate(){
		RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
		//confirm确认
		rabbitTemplate.setConfirmCallback((correlationData,ack,cause) -> {
			String msgId = correlationData.getId();
			if (ack) {
				//发送成功
				log.info("消息成功发送 , msgId: {}," ,msgId);
			} else {
				//发送失败
				log.error("消息发送失败, {}, cause: {}, msgId: {}", correlationData, cause, msgId);
			}
		});
		rabbitTemplate.setMandatory(true);
		rabbitTemplate.setReturnCallback((message,replyCode,replyText,exchange,routingKey) -> {
			//触发回调  只有交换机找不到队列时才会触发
			log.error("消息从Exchange路由到Queue失败: exchange: {}, route: {}, replyCode: {}, replyText: {}, message: {}", exchange, routingKey, replyCode, replyText, message);
		});
		return rabbitTemplate;
	}
	@Bean
	public RabbitAdmin rabbitAdmin(RabbitTemplate rabbitTemplate){
		RabbitAdmin rabbitAdmin = new RabbitAdmin(rabbitTemplate);
		rabbitAdmin.setAutoStartup(true);
		return rabbitAdmin;
	}
}
