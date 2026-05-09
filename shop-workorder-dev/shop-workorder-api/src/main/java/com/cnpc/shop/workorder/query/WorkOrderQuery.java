package com.cnpc.shop.workorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: WorkOrderQuery
 * @Author: wangyangyang
 * @Data: 2025/4/21 20:27
 * @Version 1.0
 */
@Data
public class WorkOrderQuery {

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
     * 紧急程度1:非常紧急2:紧急3一般
     */
    @ApiModelProperty(value="紧急程度1:非常紧急2:紧急3一般")
    private String urgency;

    /**
     * 工单类型1：问题 2：投诉
     */
    @ApiModelProperty(value="工单类型1：问题 2：投诉")
    private String orderType;

    /**
     * 权限控制
     */
    @ApiModelProperty(value="权限控制")
    private String createdName;

    /**
     * 服务单类型
     */
    @ApiModelProperty(value="服务单类型")
    private String serviceOrderType;

    /**
     * 查询可以转投诉的(创建投诉单时，选择服务单查询列表使用)：1.是
     */
    @ApiModelProperty(value="查询可以转投诉的(创建投诉单时，选择服务单查询列表使用)：1.是")
    private String convertibleForComplaint;
}
