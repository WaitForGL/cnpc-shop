package com.cnpc.shop.notify.aop;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.notify.constant.NotifyConstant;
import com.cnpc.shop.notify.constant.SendStatus;
import com.cnpc.shop.notify.entity.MsgNotifyRecord;
import com.cnpc.shop.notify.entity.MsgNotifyTemplate;
import com.cnpc.shop.notify.mapper.MsgNotifyRecordMapper;
import com.cnpc.shop.notify.mapper.MsgNotifyTemplateMapper;
import com.cnpc.shop.notify.utils.ParserString;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.CodeSignature;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * @author yangmingquan
 * RabbitMq 切面类
 */
@Component
@Aspect
@Slf4j
public class RabbitQueueListnerAop {

	@Autowired
	private MsgNotifyRecordMapper msgNotifyRecordMapper;

	@Autowired
	private MsgNotifyTemplateMapper msgNotifyTemplateMapper;

	@Pointcut("execution(* com.cnpc.shop.notify.listener.RabbitQueueListener.*(..))")
	private void pointCut() {
	}

	/**
	 * 操作前执行
	 * @param joinPoint
	 * @throws IOException
	 */
	@Before("pointCut()")
	public void listenerBefor(JoinPoint joinPoint) throws IOException {
		// 获取参数
		Map<String, Object> paramMap = new HashMap<>(16);
		Object[] values = joinPoint.getArgs();
		String[] names = ((CodeSignature) joinPoint.getSignature()).getParameterNames();
		for (int i = 0; i < names.length; i++) {
			paramMap.put(names[i], values[i]);
		}

		// Mq自定义参数
		String data = (String) paramMap.get("data");

		// Message参数
		Message message = (Message) paramMap.get("message");

		// channel 参数
		Channel channel = (Channel) paramMap.get("channel");

		String msgId = (String) message.getMessageProperties().getHeaders().get("spring_returned_message_correlation");
		//根据消息id查询BiddingRabbitLogs日志表
		MsgNotifyRecord msgNotifyRecord = msgNotifyRecordMapper.selectById(msgId);
		if (ObjectUtils.isEmpty(msgNotifyRecord)) {
			msgNotifyRecord = new MsgNotifyRecord();
			msgNotifyRecord.setId(msgId);
			msgNotifyRecord.setQueueName(message.getMessageProperties().getConsumerQueue());
			msgNotifyRecord.setStatus(SendStatus.SEND_SUCCESS.getValue());
			msgNotifyRecord.setTryNum(0);
			msgNotifyRecord.setCreatedTime(LocalDateTime.now());
			msgNotifyRecord.setParamJson(data);
			msgNotifyRecordMapper.insert(msgNotifyRecord);
		}

		//状态：1.消息发送中 2.消息发送成功 3.消息发送失败 4.消费成功 5.消费失败
		if (SendStatus.CONSUME_SUCCESS.getValue().equals(msgNotifyRecord.getStatus()) || msgNotifyRecord.getTryNum() > Integer.parseInt(SendStatus.TRY_NUM.getValue())) {
			//重复消费
			log.info("消息ID：{}，重复消费",msgId);
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
		}

		return;
	}

	@After("pointCut()")
	public void listenerAfter(JoinPoint joinPoint) throws IOException {
		// 获取参数
		Map<String, Object> paramMap = new HashMap<>(16);
		Object[] values = joinPoint.getArgs();
		String[] names = ((CodeSignature) joinPoint.getSignature()).getParameterNames();
		for (int i = 0; i < names.length; i++) {
			paramMap.put(names[i], values[i]);
		}

		// Mq自定义参数
		String data = (String) paramMap.get("data");

		// Message参数
		Message message = (Message) paramMap.get("message");

		// channel 参数
		Channel channel = (Channel) paramMap.get("channel");

		String msgId = (String) message.getMessageProperties().getHeaders().get("spring_returned_message_correlation");
		//根据消息id查询BiddingRabbitLogs日志表
		MsgNotifyRecord msgNotifyRecord = msgNotifyRecordMapper.selectById(msgId);

		//处理业务逻辑
		Map map = JSON.parseObject(data, Map.class);
		String format = "";
		String templateCode = String.valueOf(map.get("templateCode"));
		String content = String.valueOf(map.get("content"));
		String recId = String.valueOf(map.get("recId"));
		String title = String.valueOf(map.get("title"));
		Map<String, String> params = map.get("params") == null ? null : (Map<String, String>) map.get("params");
		if (map.get(NotifyConstant.TEMPLATE_CODE) != null) {
			MsgNotifyTemplate msgNotifyTemplate = msgNotifyTemplateMapper.selectOne(Wrappers.<MsgNotifyTemplate>lambdaQuery()
					.eq(StringUtils.isNotBlank(templateCode), MsgNotifyTemplate::getTemplateCode, templateCode));
			if (ObjectUtils.isEmpty(msgNotifyTemplate)) {
				log.info("未找到"+templateCode+"此模板");
				msgNotifyRecord.setMoreContent("未找到"+templateCode+"此模板");
				msgNotifyRecordMapper.updateById(msgNotifyRecord);
				format = content;
			} else {
				//解析占位符
				format = ParserString.parse0(msgNotifyTemplate.getContent(), params);
			}

		} else {
			format = content;
		}
		msgNotifyRecord.setSendSys(SendStatus.SEND_SYS_ONE.getValue());
		msgNotifyRecord.setRecId(recId);
		msgNotifyRecord.setContent(format);
		msgNotifyRecord.setTitle(title);
		log.info("发送的信息为:"+format);
		//处理成功  更新状态
		channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
		msgNotifyRecord.setStatus(SendStatus.CONSUME_SUCCESS.getValue());
		msgNotifyRecord.setReadStatus(SendStatus.READ_STATUS_TWO.getValue());
		msgNotifyRecord.setSuccTime(LocalDateTime.now());
		msgNotifyRecordMapper.updateById(msgNotifyRecord);
		log.info("消费成功，消息ID：{}",msgId);
	}


	@AfterThrowing(value="pointCut()",throwing="ex")
	public void doAfterThrow(JoinPoint joinPoint,Throwable ex) throws IOException {
		// 获取参数
		Map<String, Object> paramMap = new HashMap<>(16);
		Object[] values = joinPoint.getArgs();
		String[] names = ((CodeSignature) joinPoint.getSignature()).getParameterNames();
		for (int i = 0; i < names.length; i++) {
			paramMap.put(names[i], values[i]);
		}
		// Message参数
		Message message = (Message) paramMap.get("message");

		// channel 参数
		Channel channel = (Channel) paramMap.get("channel");

		String msgId = (String) message.getMessageProperties().getHeaders().get("spring_returned_message_correlation");
		//根据消息id查询BiddingRabbitLogs日志表
		MsgNotifyRecord msgNotifyRecord = msgNotifyRecordMapper.selectById(msgId);


		if (msgNotifyRecord.getTryNum() >= Integer.parseInt(SendStatus.TRY_NUM.getValue())) {
			//多次消费不成功 自动接收
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
			log.error("多次消费失败，消息ID：{}",msgId);
		} else {
			//消费失败 拒收 重回队列
			channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,true);
			log.error("消费失败，消息ID：{}",msgId);
			msgNotifyRecord.setTryNum(msgNotifyRecord.getTryNum()+1);
		}
		msgNotifyRecord.setStatus(SendStatus.CONSUME_FAILD.getValue());
		msgNotifyRecord.setMoreContent(ex.getMessage());
		msgNotifyRecordMapper.updateById(msgNotifyRecord);

	}
}
