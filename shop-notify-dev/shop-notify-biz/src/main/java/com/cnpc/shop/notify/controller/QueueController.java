package com.cnpc.shop.notify.controller;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.cnpc.shop.admin.api.entity.UserDevice;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.util.R;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.common.security.annotation.Inner;
import com.cnpc.shop.notify.constant.SendStatus;
import com.cnpc.shop.notify.dto.AppPushDTO;
import com.cnpc.shop.notify.service.QueueService;
import com.cnpc.shop.notify.utils.AppPushUtil;
import com.cnpc.shop.notify.vo.SendMessageVo;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @author wuzhenyong
 * ClassName:QueueController.java
 * date:2021-04-25 14:29
 * Description: 队列管理
 */
@RestController
@AllArgsConstructor
@RequestMapping("/queue")
public class QueueController {
	private final QueueService queueService;

	/**
	 * 创建队列
	 * @param queueName
	 * @return {@link R<String>}
	 */
	@PostMapping("/createQueue/{queueName}")
	@Inner(false)
	public R<String> createQueue(@PathVariable String queueName) {
		return R.ok(queueService.createQueue(queueName));
	}

	/**
	 * 删除队列
	 * @param queueName
	 * @return {@link R<Boolean>}
	 */
	@DeleteMapping("/deleteQueue/{queueName}")
	@Inner(false)
	public R<Boolean> deleteQueue(@PathVariable String queueName) {
		return R.ok(queueService.deleteQueue(queueName));
	}

	/**
	 * 检查队列信息
	 * @param queueName 队列名称
	 * @return {@link R<QueueInformation>}
	 */
	@GetMapping("/getQueueInfo/{queueName}")
	@Inner(false)
	public R<QueueInformation> getQueueInfo(@PathVariable String queueName) {
		return R.ok(queueService.getQueueInfo(queueName));
	}

	/**
	 * 发送RabbitMq消息
	 * @param sendMessageVo 消息体
	 * @return R
	 */
	@Inner
	@ApiOperation(value = "发送RabbitMq消息")
	@PostMapping("/sendMessage")
	public R sendMessage(@RequestBody SendMessageVo sendMessageVo) {
		Map<String,String> paramMap = new HashMap<>(16);
		paramMap.put("recId", sendMessageVo.getRecName());
		paramMap.put("title", sendMessageVo.getTitle());
		paramMap.put("content", sendMessageVo.getConten());
		paramMap.put("msgType", sendMessageVo.getMsgType());

		RabbitTemplate rabbitTemplate = SpringContextHolder.getBean(RabbitTemplate.class);
		//rabbitmq 消息通知
		rabbitTemplate.convertAndSend("",sendMessageVo.getKey(), JSON.toJSONString(paramMap), message -> {
			//消息持久化
			message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
			return message;
		},new CorrelationData(UUID.randomUUID().toString().replaceAll("-", "")));

		return R.ok();
	}

	@GetMapping("/sendMsg/{id}/{msg}")
	@Inner(false)
	public R sendMsg(@PathVariable String id, @PathVariable String msg) {
		SimpMessagingTemplate simpMessagingTemplate = SpringContextHolder.getBean(SimpMessagingTemplate.class);
		String target = "";
		// PDA
		target = String.format("/oa/%s/%s", id, SendStatus.WEBSOCKET_SEND_SYS_THREE.getDescription());
		simpMessagingTemplate.convertAndSend(target, msg);
		return R.ok();

	}

	@GetMapping("/testPush/{cid}")
	@Inner(false)
	public R testPush(@PathVariable("cid") String cid) {
		Map<String, String> sendData = new HashMap<>(16);
		sendData.put("id", "主键");
		sendData.put("title", "我是标题");
		sendData.put("businessCode", "业务单号");
		sendData.put("context", "我是内容");
		sendData.put("msgType", "消息类型");
		sendData.put("badge", "6");
		AppPushUtil.pushByCid(cid, sendData);
		return R.ok();
	}

	@Inner(false)
	@GetMapping("/badgePush/{cid}")
	public R<Boolean> badgePush(@PathVariable("cid") String cid) {
		Map<String, String> sendData = new HashMap<>(16);
		// 已读类型
		sendData.put("type", "read");
		sendData.put("badge", "9");
		AppPushUtil.pushByCid(cid, sendData);
		return R.ok();
	}
}
