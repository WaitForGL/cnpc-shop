package com.cnpc.shop.notify.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 私有消息通知信息记录表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@Data
@TableName("msg_notify_record")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "私有消息通知信息记录表")
public class MsgNotifyRecord extends Model<MsgNotifyRecord> {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId(type = IdType.INPUT)
	@ApiModelProperty(value="主键")
	private String id;

	/**
	 * 发送系统：1.小程序  2.pc端  3.公众号 4.短信
	 */
	@ApiModelProperty(value="发送系统：1.小程序  2.pc端  3.公众号 4.短信")
	private String sendSys;

	/**
	 * 发送者id，如果为0则表示是系统发送
	 */
	@ApiModelProperty(value="发送者id，如果为0则表示是系统发送")
	private String sendId;

	/**
	 * 接收者id
	 */
	@ApiModelProperty(value="接收者id")
	private String recId;

	/**
	 * 标题
	 */
	@ApiModelProperty(value="标题")
	private String title;

	/**
	 * 内容，带占位符:【腾讯】您已从腾讯公司成功提现100元。
	 */
	@ApiModelProperty(value="内容，带占位符:【腾讯】您已从腾讯公司成功提现100元。")
	private String content;

	/**
	 * 更多内容
	 */
	@ApiModelProperty(value="更多内容")
	private String moreContent;

	/**
	 * 跳转链接
	 */
	@ApiModelProperty(value="跳转链接")
	private String hyperlink;

	/**
	 * 描述
	 */
	@ApiModelProperty(value="描述")
	private String remark;

	/**
	 * 是否已读 1已读 2未读
	 */
	@ApiModelProperty(value="是否已读 1已读 2未读")
	private String readStatus;

	/**
	 * 队列名称
	 */
	@ApiModelProperty(value="队列名称")
	private String queueName;

	/**
	 * 重试次数
	 */
	@ApiModelProperty(value="重试次数")
	private Integer tryNum;

	/**
	 * 状态：1.消息发送中 2.消息发送成功 3.消息发送失败 4.消费成功 5.消费失败
	 */
	@ApiModelProperty(value="状态：1.消息发送中 2.消息发送成功 3.消息发送失败 4.消费成功 5.消费失败")
	private String status;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private LocalDateTime createdTime;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间")
	private LocalDateTime updatedTime;

	/**
	 * 成功时间
	 */
	@ApiModelProperty(value="成功时间")
	private LocalDateTime succTime;

	/**
	 * 消息类型：1、领用通知；2、退库通知；3、变更通知；4、借用通知；5、归还通知；6、维修通知；7、盘点通知；8、报废通知
	 */
	@ApiModelProperty(value="消息类型：1、领用通知；2、退库通知；3、变更通知；4、借用通知；5、归还通知；6、维修通知；7、盘点通知；8、报废通知")
	private String msgType;

	/**
	 * 业务代码，与业务表关联
	 */
	@ApiModelProperty(value="业务代码，与业务表关联")
	private String businessCode;

	/**
	 * 是否已处理：1、未处理；2、已处理
	 */
	@ApiModelProperty(value="是否已处理：1、未处理；2、已处理")
	private String handleFlag;

	/**
	 * 入参JSON
	 */
	@ApiModelProperty(value="入参JSON")
	private String paramJson;
}
