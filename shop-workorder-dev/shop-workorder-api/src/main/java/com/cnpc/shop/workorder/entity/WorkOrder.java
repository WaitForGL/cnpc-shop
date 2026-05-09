package com.cnpc.shop.workorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

/**
 * 工单表
 *
 * @author yangmingquan
 * @date 2025-04-21 15:55:29
 */
@Data
@TableName("tb_work_order")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "工单表")
public class WorkOrder extends Model<WorkOrder> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
    private Long id;


    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value = "乐观锁")
    @Version
    private Integer revision;

    /**
     * 工单编号
     */
    @ApiModelProperty(value="工单编号")
    private String workOrderCode;

    /**
     * 整体工单状态 -1:已关单 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效
     * 问题工单状态：3:待处理 4:正在处理 6:待客户确认 7:已完成
     * 投诉工单状态：1:待审核 2:已驳回 3:待处理 4:正在处理 8.诉求执行中 9.诉求期到，投诉已生效 7:已完成（客户关单） -1:已关单(投诉专员确认不是投诉)
     */
    @ApiModelProperty(value="整体工单状态 -1:已关单 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效")
    private String workOrderStatus;

    /**
     * 关联工单类型id
     */
    @ApiModelProperty(value="关联工单类型id")
    private Long workOrderTypeId;

    /**
     * 关联工单名称，带层级
     */
    @ApiModelProperty(value="关联工单名称，带层级")
    private String workOrderTypeName;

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
     * 是否评价1:评价 2：待评价
     */
    @ApiModelProperty(value="是否评价1:已评价 2：未评价")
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
     * 工单类型1：问题 2：投诉
     */
    @ApiModelProperty(value="工单类型1：问题 2：投诉")
    private String orderType;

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
     * 投诉单诉求确认日期(往后推五个工作日计算使用，即为投诉单)
     */
    @ApiModelProperty(value="投诉单诉求确认日期(往后推五个工作日计算使用，即为投诉单)")
    private LocalDateTime confirmationClaimDate;

    /**
     * 诉求执行日期已过五个工作日，已转为正式的投诉单：1.是 0.否
     */
    @ApiModelProperty(value="诉求执行日期已过五个工作日，已转为正式的投诉单：1.是 0.否")
    private String isComplaint;

    /**
     * 诉求单客户关闭时间
     */
    @ApiModelProperty(value="诉求单客户关闭时间")
    private LocalDateTime confirmationFinishDate;
}