package com.cnpc.shop.notify.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 公有消息通知信息记录表
 *
 * @author zhaosida
 * @date 2021年07月05日11:16:52
 */

@Data
@TableName("tb_private_message")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "审核消息")
public class PrivateMessage extends Model<PrivateMessage> {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(type = IdType.ASSIGN_ID)
	private String id;

	/**
	 * 消息ID
	 */
	@ApiModelProperty(value = "消息ID")
	private String messageId;

	/**
	 * 业务编码
	 */
	@ApiModelProperty(value = "业务编码")
	private String businessCode;

	/**
	 * 发送人
	 */
	@ApiModelProperty(value = "发送人")
	private String sendUserName;

	/**
	 * 接收人
	 */
	@ApiModelProperty(value = "接收人")
	private String acceptUserName;

	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;

	/**
	 * 消息内容
	 */
	@ApiModelProperty(value = "消息内容")
	private String context;

	/**
	 * 发送时间
	 */
	@ApiModelProperty(value = "发送时间")
	private LocalDateTime sendTime;

	/**
	 * 审核时间
	 */
	@ApiModelProperty(value = "审核时间")
	private LocalDateTime approveTime;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createdTime;

	/**
	 * 消息类型：1、评审提示
	 */
	@ApiModelProperty(value = "消息类型：1、电商评审 2 工单问题 3投诉建议")
	private String messageType;

	/**
	 * 审核状态：1、未审核；2、已审核
	 */
	@ApiModelProperty(value = "审核状态：1、未审核；2、已审核")
	private String approveStatus;

	/**
	 * 发送系统：电商系统
	 */
	@ApiModelProperty(value = "发送系统：1、电商系统 2站内消息 工单问题 3站内消息 投诉建议")
	private String sendSys;

	/**
	 * 跳转链接
	 */
	@ApiModelProperty(value = "跳转链接")
	private String hyperlink;

	/**
	 * 是否已读：1已读 2未读
	 */
	@ApiModelProperty(value = "是否已读：1已读 2未读")
	private String readStatus;

	/**
	 * 当前审批节点
	 */
	@ApiModelProperty(value = "当前审批节点")
	@TableField(exist = false)
	private String currentNode;

	/**
	 * 申请单号
	 */
	@ApiModelProperty(value = "申请单号")
	private String orderCode;

	/**
	 * 申请ID
	 */
	@ApiModelProperty(value = "申请单ID")
	private String orderId;


	/**
	 * 已读时间
	 */
	@ApiModelProperty(value = "已读时间")
	private LocalDateTime readTime;

	/**
	 * 未读数量
	 */
	@ApiModelProperty(value = "未读总数量")
	@TableField(exist = false)
	private String noReadSum;

	/**
	 * 未读数量工单问题
	 */
	@ApiModelProperty(value = "未读数量工单问题")
	@TableField(exist = false)
	private String noWordOrderReadSum;

	/**
	 * 未读数量投诉建议
	 */
	@ApiModelProperty(value = "未读数量投诉建议")
	@TableField(exist = false)
	private String noComplaintReadSum;


	/**
	 * 申请单号
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "流程实例ID")
	private String procInstId;

	/**
	 * 审批状态
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "审批状态")
	private String result;

	/**
	 * 申请单号
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "定义流程实例ID")
	private String procDefId;

	/**
	 * 申请单号
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "业务key")
	private String businessKey;

	/**
	 * 申请单号
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "任务Id")
	private String taskId;

	/**
	 * 发起人
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "发起人")
	private String userName;

	/**
	 * 标题
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "标题")
	private String detailTitle;

	/**
	 * 标题
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "部门名称")
	private String deptName;

	/**
	 * 表单JSON数据
	 */
	@ApiModelProperty(value = "表单JSON数据")
	@TableField(exist = false)
	private Map<String, Object> map;

	/**
	 * 撤回状态 1撤回
	 */
	@ApiModelProperty(value = "撤回状态 1撤回 ")
	private String withdrawStatus;

	/**
	 * 当前是否有审批按钮；0没有 1有
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "当前是否有审批按钮；0没有 1有")
	private String operateAuth;

	/**
	 * 分组ID
	 */
	@ApiModelProperty(value = "分组ID")
	private String categoryId;

	/**
	 * 分组名称
	 */
	@ApiModelProperty(value = "分组名称")
	private String categoryName;

	/**
	 * 手机号
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "手机号")
	private String mobilePhone;

	/**
	 * 文档类型
	 */
	@ApiModelProperty(value = "文档类型")
	private String documentType;

	/**
	 * 文档路径
	 */
	@ApiModelProperty(value="文档路径")
	private String documentRoute;

	/**
	 * 工单类别ID
	 */
	@ApiModelProperty(value="工单类别ID")
	private String workOrderTypeId;

	/**
	 * 工单类别名称
	 */
	@ApiModelProperty(value="工单类别名称")
	private String workOrderTypeName;

}
