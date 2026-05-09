package com.cnpc.shop.admin.util;

import com.alibaba.fastjson.JSON;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author zhaosida
 * @ClassName SendMqUtil.java
 * @date 2021年07月19日09:13:59
 * @Description Mq发送工具类
 */
@Slf4j
public class SendMqUtil {


	/**
	 * 发送通知消息
	 *
	 * @param msgType      通知类型-版本更新
	 * @param recName      接收人名称
	 * @param title        公告标题
	 * @param content      公告内容
	 * @param orderCode    公告Id
	 * @param sendUserName 发送用户名
	 */
	public static void sendVersionMessage(String msgType,
									 String recName, String title, String content,String orderCode,String sendUserName) {
		Map<String,String> paramMap = new HashMap<>(16);
		paramMap.put("recId", recName);
		paramMap.put("title", title);
		paramMap.put("content", content);
		paramMap.put("msgType", msgType);
		paramMap.put("orderCode", orderCode);
		paramMap.put("applyUserName", sendUserName);
		//rabbitmq 消息通知s
		sendMqMessage(paramMap, "site_notice_code_queue");
	}

	/**
	 * 发送Mq消息
	 * @param paramMap 发送参数
	 * @param key 通道key
	 */
	public static void sendMqMessage(Map<String,String> paramMap, String key) {
		RabbitTemplate rabbitTemplate = SpringContextHolder.getBean(RabbitTemplate.class);
		//rabbitmq 消息通知
		rabbitTemplate.convertAndSend("",key, JSON.toJSONString(paramMap), message -> {
			//消息持久化
			message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
			return message;
		},new CorrelationData(UUID.randomUUID().toString().replaceAll("-", "")));
	}

}
