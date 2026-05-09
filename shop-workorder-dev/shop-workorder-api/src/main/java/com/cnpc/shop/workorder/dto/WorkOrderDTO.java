package com.cnpc.shop.workorder.dto;

import com.cnpc.shop.workorder.entity.WorkOrderPurchaseOrder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @title: WorkOrderDTO
 * @Author: wangyangyang
 * @Data: 2025/4/22 9:03
 * @Version 1.0
 */
@Data
public class WorkOrderDTO {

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
     * 附件名称
     */
    @ApiModelProperty(value="附件名称")
    private List<AnnexDTO> annexList;

    /**
     * 提醒方式1:短信2:邮箱3:站内信
     */
    @ApiModelProperty(value="提醒方式1:短信2:邮箱3:站内信")
    private String messageReceptionMethod;

    /**
     * 工单类型1：问题 2：投诉
     */
    @ApiModelProperty(value="工单类型1：问题 2：投诉")
    private String orderType;

    /**
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long associationOrderId;

    /**
     * 服务单类型(工单-服务单)枚举值
     */
    @ApiModelProperty(value="服务单类型(工单-服务单)枚举值")
    private String serviceOrderType;

    @ApiModelProperty(value="工单采购订单表")
    private List<WorkOrderPurchaseOrderDTO> workOrderPurchaseOrders;

}