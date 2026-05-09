package com.cnpc.shop.workorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @title: WorkOrderVO
 * @Author: wangyangyang
 * @Data: 2025/4/21 20:29
 * @Version 1.0
 */
@Data
public class WorkOrderVO {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 创建人名称
     */
    @ApiModelProperty(value = "创建人名称")
    private String createdByName;

    /**
     * 更新人
     */
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updatedTime;


    /**
     * 工单编号
     */
    @ApiModelProperty(value="工单编号")
    private String workOrderCode;

    /**
     * 工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成
     */
    @ApiModelProperty(value="工单状态1:待审核2：已驳回3:待处理4:正在处理5:已撤销6:待客户确认7:已完成")
    private String workOrderStatus;

    /**
     * 关联工单类型id
     */
    @ApiModelProperty(value="关联工单类型id")
    private Long workOrderTypeId;

    /**
     * 企业或个人信息
     */
    @ApiModelProperty(value="企业或个人信息")
    private String enterpriseOrPersonalInformation;

    /**
     * 姓名
     */
    @ApiModelProperty(value="姓名")
    private String name;

    /**
     * 邮箱
     */
    @ApiModelProperty(value="邮箱")
    private String email;

    /**
     * 紧急程度1:非常紧急2:紧急3一般
     */
    @ApiModelProperty(value="紧急程度1:非常紧急2:紧急3一般")
    private String urgency;

    /**
     * 手机号
     */
    @ApiModelProperty(value="手机号")
    private String phoneNumber;

    /**
     * 问题描述
     */
    @ApiModelProperty(value="问题描述")
    private String problemDescription;

    /**
     * 附件地址多个逗号分隔
     */
    @ApiModelProperty(value="附件地址多个逗号分隔")
    private String annexUrl;

    /**
     * 附件名称多个逗号分隔
     */
    @ApiModelProperty(value="附件名称多个逗号分隔")
    private String annexName;

    /**
     * 提醒方式1:短信2:邮箱3:站内信
     */
    @ApiModelProperty(value="提醒方式1:短信2:邮箱3:站内信")
    private String messageReceptionMethod;

    /**
     * 关联负责工程师
     */
    @ApiModelProperty(value="关联负责工程师")
    private String engineerUsername;

    /**
     * 关联负责工程师
     */
    @ApiModelProperty(value="关联负责工程师名称")
    private String engineerUserFullName;


    /**
     * 评价
     */
    @ApiModelProperty(value="评价")
    private String evaluate;

    /**
     * 意见反馈
     */
    @ApiModelProperty(value="意见反馈")
    private String suggestion;

    /**
     * 关单原因
     */
    @ApiModelProperty(value="关单原因")
    private String reasonForCustomsClearance;

    /**
     * 是否为投诉类型
     */
    @ApiModelProperty(value="是否为投诉类型")
    private String isComplaint;

    /**
     * 是否评价1:评价 2：待评价
     */
    @ApiModelProperty(value="是否评价1:评价 2：待评价")
    private String isEvaluated;

    /**
     * 评价内容
     */
    @ApiModelProperty(value="评价内容")
    private String evaluationContent;

    /**
     * 评价星级 / 评分
     */
    @ApiModelProperty(value="评价星级 / 评分")
    private Integer ratingScore;

    /**
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long associationOrderId;

    /**
     * 关联工单code
     */
    @ApiModelProperty(value="关联工单code")
    private String associationOrderCode;

    /**
     * 关联工单
     */
    @ApiModelProperty(value="关联工单")
    private WorkOrderVO associationOrder;

    /**
     * 工单类型1：问题 2：投诉
     */
    @ApiModelProperty(value="工单类型1：问题 2：投诉")
    private String orderType;

    /**
     * 最后消息时间
     */
    @ApiModelProperty(value="最后消息时间")
    private LocalDateTime lastMessageTime;

    /**
     * 未读消息数量
     */
    @ApiModelProperty(value="未读消息数量")
    private Integer unreadQuantity;

    /**
     * 是否可转投诉1：可转投诉 2：不可转投诉
     */
    @ApiModelProperty(value="是否可转投诉1：可转投诉 2：不可转投诉")
    private String isTransferableComplaint;

    /**
     * 关联工单名称，带层级
     */
    @ApiModelProperty(value="关联工单名称，带层级")
    private String workOrderTypeName;

    /**
     * 客户录入的关联工单类型id(只用于客户展示使用，不是最终的结果)
     */
    @ApiModelProperty(value="客户录入的关联工单类型id(只用于客户展示使用，不是最终的结果)")
    private Long customerWorkOrderTypeId;

    /**
     * 客户录入的关联工单类型名称(只用于客户展示使用，不是最终的结果)
     */
    @ApiModelProperty(value="客户录入的关联工单类型名称(只用于客户展示使用，不是最终的结果)")
    private String customerWorkOrderTypeName;

    /**
     * 投诉单诉求确认日期
     */
    @ApiModelProperty(value="投诉单诉求确认日期")
    private LocalDateTime confirmationClaimDate;

    /**
     * 诉求单客户关闭时间
     */
    @ApiModelProperty(value="诉求单客户关闭时间")
    private LocalDateTime confirmationFinishDate;

    /**
     * 诉求处理工作日天数
     */
    @ApiModelProperty(value="诉求处理工作日天数")
    private Integer handlingWorkingDays;

    /**
     * 诉求处理限期时间
     */
    @ApiModelProperty(value="诉求处理限期时间")
    private LocalDateTime limitingDate;

    /**
     * 只能查看标识：1.只能查看（管理员查看工单使用）
     */
    @ApiModelProperty(value="只能查看标识：1.只能查看（管理员查看工单使用）")
    private String onlyViewFlag;
}
