package com.cnpc.shop.notify.constant;

import lombok.Getter;

/**
 * @author zhaosida
 * date 2021年04月30日09:15:01
 * description 发送状态枚举类
 */
@Getter
public enum SendStatus {
	/**
	 * 消息发送中
	 */
	SENDING("1", "消息发送中"),
	/**
	 * 消息发送成功
	 */
	SEND_SUCCESS("2", "消息发送成功"),
	/**
	 * 消息发送失败
	 */
	SEND_FAILD("3", "消息发送失败"),
	/**
	 * 消费成功
	 */
	CONSUME_SUCCESS("4", "消费成功"),
	/**
	 * 消费失败
	 */
	CONSUME_FAILD("5", "消费失败"),
	/**
	 * 默认最大重试次数
	 */
	TRY_NUM("1","默认最大重试次数"),


	/**
	 * 审批通知
	 */
	MSG_TYPE_ONE("1", "评审通知"),
	/**
	 * 公告通知
	 */
	MSG_TYPE_TWO("2", "公告通知"),
	/**
	 * 版本更新通知
	 */
	MSG_TYPE_THREE("3", "版本更新通知"),

	/**
	 * 人事测评通知
	 */
	MSG_TYPE_TEN("10","人事测评通知"),

	/**
	 * 人事测评通知
	 */
	MSG_TYPE_ELEVEN("11","智慧监督通知"),

	/**
	 * 督办事项催办通知
	 */
	MSG_TYPE_TWELVE("12","督办事项催办通知"),

	/**
	 * 未处理
	 */
	HANDLE_FLAG_ONE("1", "未处理"),
	/**
	 * 已处理
	 */
	HANDLE_FLAG_TWO("2", "已处理"),

	/**
	 * 系统
	 */
	SEND_SYS_ONE("1", "电商系统通知"),
	/**
	 * 短信
	 */
	SEND_SYS_TWO("2", "人事测评消息通知"),
	/**
	 * 微信
	 */
	SEND_SYS_THREE("3", "满意度调查消息通知"),

	/**
	 * 微信
	 */
	SEND_SYS_FOUR("4", "智慧监督消息通知"),

	/**
	 * 已读
	 */
	READ_STATUS_ONE("1","已读"),
	/**
	 * 未读
	 */
	READ_STATUS_TWO("2","未读"),

	/**
	 * 消息通知通道
	 */
	SITE_NOTICE_CODE_QUEUE ("site_notice_code_queue", "消息通知通道"),
	/**
	 * 1全平台，2、管理端，3、app端，4、门户端
	 */
	WEBSOCKET_SEND_SYS_ONE("1", "all"),
	/**
	 * admin
	 */
	WEBSOCKET_SEND_SYS_TWO("2", "admin"),
	/**
	 * app
	 */
	WEBSOCKET_SEND_SYS_THREE("3", "app"),
	/**
	 * center
	 */
	WEBSOCKET_SEND_SYS_FOUR("4", "center"),
	;




	/**
	 * value
	 */
	private String value;

	/**
	 * description
	 */
	private String description;

	SendStatus(String value, String description) {
		this.value = value;
		this.description = description;
	}

	/**
	 * FORM表单类型复选框
	 */
	public static  final String FORM_TYPE_CHECKBOX = "checkbox";

	/**
	 * FORM表单类型选择框
	 */
	public static  final String FORM_TYPE_SELECT = "select";

	/**
	 * FORM表单类型选择框
	 */
	public static  final String FORM_TYPE_RADIO = "radio";

}
