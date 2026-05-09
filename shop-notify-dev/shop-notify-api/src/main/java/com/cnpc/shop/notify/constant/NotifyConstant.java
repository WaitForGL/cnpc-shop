package com.cnpc.shop.notify.constant;

/**
* @ClassName NotifyConstant.java
* @author zhangshuai
* @date 2022/9/27
* @Description notify模块常量
*/
public class NotifyConstant {

	private NotifyConstant(){
		throw new IllegalStateException("常量不允许被实例化");
	}



	/**
	 * 消息状态 未读
	 */
	public static final  Integer HASH_MAP_INIT_SIZE = 16;

	/**
	 * 阅读统计-已读数量
	 */
	public static final  String HAVE_READ_COUNT_STRING = "haveRead";

	/**
	 * 阅读统计-未读数量
	 */
	public static final  String UNREAD_COUNT_STRING = "unread";

	/**
	 * 消息状态 已读
	 */
	public static final  String MESSAGE_READ_STATUS_HAVE_READ = "1";


	/**
	 * 消息状态 未读
	 */
	public static final  String MESSAGE_READ_STATUS_UNREAD = "2";


	/**
	 * excel导出文件格式
	 */
	public static final  String EXCEL_EXPORT_FORMAT = ".xls";

	/**
	 * excel导出文件格式
	 */
	public static final  String EXCEL_EXPORT_PREFIX_FORMAT = "阅读统计";


	/**
	 * excel导出文件格式
	 */
	public static final  String EXCEL_EXPORT_SHEET_NAME = "数据";


	/**
	 * 消息状态 已读
	 */
	public static final  String MESSAGE_READ_STATUS_HAVE_READ_STRING = "是";


	/**
	 * 消息状态 未读
	 */
	public static final  String MESSAGE_READ_STATUS_UNREAD_STRING = "否";

	/**
	 * 消息通知类型 -公告通知
	 */
	public static  final String MESSAGE_TYPE_NOTICE = "2";


	/**
	 * 消息通知类型 -催办消息
	 */
	public static  final String MESSAGE_TYPE_URGE = "12";

	/**
	 * 发送系统 电商平台
	 */
	public static  final String SEND_SYS_SHOP= "1";

	/**
	 * 消息类型  工单问题
	 */
	public static  final String MESSAGE_TYPE_WORK_ORDER = "2";

	/**
	 * 消息类型 投诉建议
	 */
	public static  final String SEND_SYS_COMPLAINT = "3";


	public static  final String  TEMPLATE_CODE="templateCode";

	public static  final String HEARTABEAT="心跳ing" ;

	public static  final String TITLE_USERNAME="提" ;
}
