package com.cnpc.shop.notify.utils;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.cnpc.shop.admin.api.dto.UserInfo;
import com.cnpc.shop.admin.api.entity.SysSocialDetails;
import com.cnpc.shop.admin.api.feign.RemoteSocialDetailsService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.enums.LoginTypeEnum;
import com.cnpc.shop.common.core.util.SpringContextHolder;
import com.cnpc.shop.notify.constant.SendStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 发送消息工具类
 *
 * @author zhaosida
 * @date 2021年08月17日10:23:08$
 **/
@Slf4j
@Component
public class SendMessageUtil {

	/**
	 * 发送MQ消息
	 */
	public static void sendMqMessage(String key, SendStatus sendStatus, String recName, String title, String conten,
									 Map params, String sendName, String templateCode) {
		// 获取当前节点审核人信息
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Map<String,Object> paramMap = new HashMap<>(16);
		paramMap.put("recId", recName);
		paramMap.put("title", title);
		paramMap.put("content", conten);
		paramMap.put("msgType", sendStatus.getValue());
		paramMap.put("params", params);
		paramMap.put("applyUserName", sendName);
		paramMap.put("templateCode", templateCode);
		//rabbitmq 消息通知
		sendMqMessage(paramMap, key);
	}

	/**
	 * 发送Mq消息
	 * @param paramMap 发送参数
	 * @param key 通道key
	 */
	public static void sendMqMessage(Map<String,Object> paramMap, String key) {
		RabbitTemplate rabbitTemplate = SpringContextHolder.getBean(RabbitTemplate.class);
		//rabbitmq 消息通知
		rabbitTemplate.convertAndSend("",key, JSON.toJSONString(paramMap), message -> {
			//消息持久化
			message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
			return message;
		},new CorrelationData(UUID.randomUUID().toString().replaceAll("-", "")));
	}

	/**
	 * 发送短信通知
	 * @param acceptUserName 接收人
	 * @param code 短信Code
	 * @param params 参数
	 */
	public static void sendPoneMessage(String acceptUserName, String code, Map params) {


	}


	public static void sendMiniMessage(String recId, Map params, String templateCode ) {
		log.info("发送用户订阅消息，接受者::{}", recId);

		RemoteUserService remoteUserService = SpringContextHolder.getBean(RemoteUserService.class);

		RemoteSocialDetailsService remoteSocialDetailsService = SpringContextHolder.getBean(RemoteSocialDetailsService.class);

		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		// 进行小程序通知 通过username获取用户信息
		UserInfo userInfo = remoteUserService.info(recId, SecurityConstants.FROM_IN).getData();


		// 判断用户是否存在OPENID
		if (StringUtils.isBlank(userInfo.getSysUser().getMiniOpenid())) {
			return;
		}

		log.info("用户OPENID:: {}", userInfo.getSysUser().getMiniOpenid());

		// 查询小程序的APPID APPSECRET
		SysSocialDetails socialDetails = remoteSocialDetailsService.getSysSocialDetailsByType(LoginTypeEnum.MINI_APP.getType(), SecurityConstants.FROM_IN).getData();
		log.info("AppId :: {}, AppSecret: {}", socialDetails.getAppId(), socialDetails.getAppSecret());
		String accessToken = getAccessToken(socialDetails.getAppId(), socialDetails.getAppSecret());

		log.info("AccessToken::{}", accessToken);

		// 整理URl
		String url = String.format(SecurityConstants.MINI_APP_SEND_MESSAGE_URL, accessToken);

		Map<String, Object> requestMap = new HashMap<>(16);
		requestMap.put("touser", userInfo.getSysUser().getMiniOpenid());
		requestMap.put("template_id", templateCode);
		// 整理模板参数
		requestMap.put("data", params);

		requestMap.put("lang", "zh_CN");

		// 获取返回结果
		log.info("消息订阅请求参数:{}", requestMap);
		String result = HttpUtil.post(url, JSONObject.toJSONString(requestMap));

		log.info("消息订阅发送结果:{}", result);

	}

	/**
	 * 获取accessToken
	 * @param appid appid
	 * @param appsecret appsecret
	 * @return access_token
	 */
	static String getAccessToken(String appid, String appsecret) {
		//获取access_token
		String url = String.format(SecurityConstants.MINI_APP_TOKE_URL, appid,
				appsecret);
		String json = HttpUtil.get(url);
		JSONObject jsonObject = JSON.parseObject(json);

		return jsonObject.get("access_token").toString();
	}
}
