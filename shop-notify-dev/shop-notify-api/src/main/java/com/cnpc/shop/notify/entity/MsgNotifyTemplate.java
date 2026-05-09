package com.cnpc.shop.notify.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 私有消息通知模板表
 *
 * @author yangmingquan
 * @date 2021-06-21 17:46:37
 */
@Data
@TableName("msg_notify_template")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "私有消息通知模板表")
public class MsgNotifyTemplate extends Model<MsgNotifyTemplate> {

	private static final long serialVersionUID = 1L;

	/**
	 * 创建人
	 */
	@ApiModelProperty(value="创建人")
	@TableField(fill = FieldFill.INSERT)
	private String createdUser;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createdTime;

	/**
	 * 更新人
	 */
	@ApiModelProperty(value="更新人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String updatedUser;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间")
	@TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updatedTime;

	/**
	 * 主键
	 */
	@TableId(type = IdType.ASSIGN_ID)
	@ApiModelProperty(value="主键")
	private Long id;

	/**
	 * 消息模板code  MSG_TYPE_ONE:资产领用通知
	 */
	@ApiModelProperty(value="消息模板code  MSG_TYPE_ONE:资产领用通知")
	private String templateCode;

	/**
	 * 模板替换参数
	 */
	@ApiModelProperty(value = "模板替换参数")
	private String parameter;

	/**
	 * 通知渠道 1系统 2短信 3微信
	 */
	@ApiModelProperty(value="通知渠道 1系统 2短信 3微信")
	private String notifyChannel;

	/**
	 * 消息语言:zh/en
	 */
	@ApiModelProperty(value="消息语言:zh/en")
	private String msgLanguage;

	/**
	 * 模板标题
	 */
	@ApiModelProperty(value="模板标题")
	private String title;

	/**
	 * 模板内容，带占位符:【腾讯】您已从${company}公司成功提现${amount}元。
	 */
	@ApiModelProperty(value="模板内容，带占位符:【腾讯】您已从${company}公司成功提现${amount}元。")
	private String content;

	/**
	 * 外部模板code，对应第三方的短信模板code
	 */
	@ApiModelProperty(value="外部模板code，对应第三方的短信模板code")
	private String outTemplateCode;

	/**
	 * 备注
	 */
	@ApiModelProperty(value="备注")
	private String remark;

}
