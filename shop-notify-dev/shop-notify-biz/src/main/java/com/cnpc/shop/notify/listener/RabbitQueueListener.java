package com.cnpc.shop.notify.listener;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cnpc.shop.admin.api.dto.UserInfo;
import com.cnpc.shop.admin.api.entity.SysSocialDetails;
import com.cnpc.shop.admin.api.entity.UserDevice;
import com.cnpc.shop.admin.api.feign.RemoteSocialDetailsService;
import com.cnpc.shop.admin.api.feign.RemoteUserDeviceService;
import com.cnpc.shop.admin.api.feign.RemoteUserService;
import com.cnpc.shop.common.core.constant.SecurityConstants;
import com.cnpc.shop.common.core.constant.enums.LoginTypeEnum;
import com.cnpc.shop.notify.constant.SendStatus;
import com.cnpc.shop.notify.entity.MsgNotifyTemplate;
import com.cnpc.shop.notify.entity.PrivateMessage;
import com.cnpc.shop.notify.mapper.MsgNotifyTemplateMapper;
import com.cnpc.shop.notify.mapper.PrivateMessageMapper;
import com.cnpc.shop.notify.service.PrivateMessageService;
import com.cnpc.shop.notify.utils.*;
import com.rabbitmq.client.Channel;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wuzhenyong
 * ClassName:RabbitQueueListener.java
 * date:2021-04-26 11:02
 * Description:
 */
@Component
@Slf4j
@AllArgsConstructor
public class RabbitQueueListener {
	private final PrivateMessageMapper privateMessageMapper;

	private final RemoteUserService remoteUserService;

	private final RemoteSocialDetailsService remoteSocialDetailsService;

	private final MsgNotifyTemplateMapper msgNotifyTemplateMapper;

	private final SimpMessagingTemplate simpMessagingTemplate;

	private final RemoteUserDeviceService remoteUserDeviceService;

	private final PrivateMessageService privateMessageService;

	@RabbitListener(queuesToDeclare = {@Queue("site_shop_code_queue")})
	@RabbitHandler
	@SneakyThrows
	public void receiveDonTask(String data, Message message, Channel channel){
		//消息id
		String msgId = (String) message.getMessageProperties().getHeaders().get("spring_returned_message_correlation");

		// 获取入参
		Map map = JSON.parseObject(data, Map.class);
		String content;
		String recId = map.get("recId") == null ? null : String.valueOf(map.get("recId"));
		String title = map.get("title") == null ? null : String.valueOf(map.get("title"));
		String msgType = map.get("msgType") == null ? null : String.valueOf(map.get("msgType"));
		String sendClient =map.get("sendClient") == null ? "3" : String.valueOf(map.get("sendClient"));
		String businessCode = map.get("businessCode") == null ? null : String.valueOf(map.get("businessCode"));
		String orderCode = map.get("orderCode") == null ? null : String.valueOf(map.get("orderCode"));
		String orderId = map.get("orderId") == null ? null : String.valueOf(map.get("orderId"));
		String applyUserName = map.get("applyUserName") == null ? null : String.valueOf(map.get("applyUserName"));
		String templateCode = map.get("templateCode") == null ? null : String.valueOf(map.get("templateCode"));
		String categoryId = map.get("categoryId") == null ? null : String.valueOf(map.get("categoryId"));
		String categoryName = map.get("categoryName") == null ? null : String.valueOf(map.get("categoryName"));
		String hyperlink = map.get("hyperlink") == null ? null : String.valueOf(map.get("hyperlink"));
		String documentType = map.get("documentType") == null ? null : String.valueOf(map.get("documentType"));
		String documentRoute = map.get("documentRoute") == null ? null : String.valueOf(map.get("documentRoute"));
		String workOrderTypeId = map.get("workOrderTypeId") == null ? null : String.valueOf(map.get("workOrderTypeId"));
		String workOrderTypeName = map.get("workOrderTypeName") == null ? null : String.valueOf(map.get("workOrderTypeName"));
		//获取发送系统
		String sendSys = map.get("sendSys") == null ? null : String.valueOf(map.get("sendSys"));

		Map<String, String> params = map.get("params") == null ? null : (Map<String, String>) map.get("params");
		// 查询消息模板信息
		MsgNotifyTemplate msgNotifyTemplate = this.msgNotifyTemplateMapper.selectOne(Wrappers.<MsgNotifyTemplate>lambdaQuery()
				.eq(MsgNotifyTemplate::getTemplateCode, templateCode));


		if (msgNotifyTemplate != null) {
			List<String> paramStrs = params == null ? new ArrayList<>() : params.values().stream().collect(Collectors.toList());
			content = ParserString.parse0(msgNotifyTemplate.getContent(), paramStrs);
			// 如果存在短信Code 给接受人发送短息
			if (StringUtils.isNotBlank(msgNotifyTemplate.getOutTemplateCode())) {
				try {
					SendMessageUtil.sendPoneMessage(recId, msgNotifyTemplate.getOutTemplateCode(), params);
				} catch (Exception e) {
					log.error("短信发送失败：：{}", e.getMessage());
				}
			}
		} else {
			content = map.get("content") == null ? null : String.valueOf(map.get("content"));
		}

		// 进行业务处理  保存消息通知
		LocalDateTime localDateTime = LocalDateTime.now();
		PrivateMessage privateMessage = new PrivateMessage();
		//消息ID
		privateMessage.setMessageId(msgId);
		//发送人
		privateMessage.setSendUserName(applyUserName);
		//接受人
		privateMessage.setAcceptUserName(recId);
		//消息类型
		privateMessage.setMessageType(msgType);
		//审核状态：1、未审核；2、已审核
		privateMessage.setApproveStatus(SendStatus.HANDLE_FLAG_ONE.getValue());
		//业务编码
		privateMessage.setBusinessCode(businessCode);
		//标题
		privateMessage.setTitle(title);
		//消息内容
		privateMessage.setContext(content);
		//发送时间
		privateMessage.setSendTime(localDateTime);
		//创建时间
		privateMessage.setCreatedTime(localDateTime);
		if (StringUtils.isBlank(sendSys)){
			//发送系统：1系统 2短信 3微信
			privateMessage.setSendSys(SendStatus.SEND_SYS_ONE.getValue());
		}else {
			//发送系统：1系统 2短信 3微信
			privateMessage.setSendSys(sendSys);
		}
		//是否已读
		privateMessage.setReadStatus(SendStatus.READ_STATUS_TWO.getValue());
		//表单编号
		privateMessage.setOrderCode(orderCode);
		//表单ID
		privateMessage.setOrderId(orderId);
		//分组名称
		privateMessage.setCategoryName(categoryName);
		//分组ID
		privateMessage.setCategoryId(categoryId);
		privateMessage.setHyperlink(hyperlink);
		//文档类型
		privateMessage.setDocumentType(documentType);
		//文档地址
		privateMessage.setDocumentRoute(documentRoute);
		if(ObjectUtils.isNotEmpty(workOrderTypeId)){
			//工单类别id
			privateMessage.setWorkOrderTypeId(workOrderTypeId);
		}
		if(ObjectUtils.isNotEmpty(workOrderTypeName)){
			//工单类别名称
			privateMessage.setWorkOrderTypeName(workOrderTypeName);
		}
		List<PrivateMessage> privateMessages = privateMessageMapper.selectList(Wrappers.<PrivateMessage>lambdaQuery()
				.eq(PrivateMessage::getMessageId, msgId)
		);
		if(ObjectUtils.isEmpty(privateMessages)){
			privateMessageMapper.insert(privateMessage);
		}
		log.info("消息通知已保存:{}", JSONObject.toJSONString(privateMessage));

		Map<String, String> sendData = new HashMap<>(16);
		sendData.put("id", String.valueOf(privateMessage.getId()));
		sendData.put("title", privateMessage.getTitle());
		sendData.put("businessCode", privateMessage.getBusinessCode());
		sendData.put("context", privateMessage.getContext());
		sendData.put("msgType", privateMessage.getMessageType());

		//发送WebSocktUtil消息支持移动端
		try{
			String jsonString = JSON.toJSONString(sendData);
			if (SendStatus.MSG_TYPE_THREE.getValue().equals(msgType)) {
				// 版本更新通知
				SocketUtil.sendAllInfo(jsonString);
			} else {
				SocketUtil.sendInfo(jsonString,recId);
			}

		}catch (Exception e){

		}

	}

	public String stripHtml(String content) {
		// <p>段落替换为换行
		content = content.replaceAll("<p .*?>", " ");
		// <br><br/>替换为换行
		content = content.replaceAll("<br\\s*/?>", " ");
		// 去掉其它的<>之间的东西
		content = content.replaceAll("\\<.*?>", "");
		// 还原HTML
		// content = HTMLDecoder.decode(content);
		return content;
	}

	/**
	 * 发送订阅消息
	 * @param recId 接受者
	 * @param title 标题
	 * @param businessCode 业务编号
	 * @param applyTime 申请时间
	 * @param applyUserName 申请人
	 */
	void sendMiniMessage(String recId, String title, String businessCode, LocalDateTime applyTime, String applyUserName) {
		log.info("发送用户订阅消息，接受者::{}", recId);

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
		requestMap.put("template_id", "1Sy4zQ-nbs-_DWhjjOfKeMs6R-TwqPSVuccDz0mbGwo");
		// 整理模板参数
		Map<String, Object> dataMap = new HashMap<>(16);
		Map<String, Object> valueMap = new HashMap<>(16);
		valueMap.put("value", title);
		dataMap.put("thing1", valueMap);
		valueMap = new HashMap<>(16);
		valueMap.put("value", businessCode);
		dataMap.put("character_string12", valueMap);
		valueMap = new HashMap<>(16);
		valueMap.put("value", applyTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
		dataMap.put("time5", valueMap);
		valueMap = new HashMap<>(16);
		valueMap.put("value", applyUserName);
		dataMap.put("name3", valueMap);
		requestMap.put("data", dataMap);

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
	String getAccessToken(String appid, String appsecret) {
		//获取access_token
		String url = String.format(SecurityConstants.MINI_APP_TOKE_URL, appid,
				appsecret);
		String json = HttpUtil.get(url);
		JSONObject jsonObject = JSON.parseObject(json);

		return jsonObject.get("access_token").toString();
	}
}
