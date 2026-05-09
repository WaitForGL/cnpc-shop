package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @title: WorkOrderFlowLogDTO
 * @Author: wangyangyang
 * @Data: 2025/4/22 9:33
 * @Version 1.0
 */
@Data
public class WorkOrderFlowLogDTO {

    /**
     * 操作人
     */
    @ApiModelProperty(value="操作人")
    private String operator;

    /**
     * 操作内容
     */
    @ApiModelProperty(value="操作内容")
    private String operation;

    /**
     * 关联工单id
     */
    @ApiModelProperty(value="关联工单id")
    private Long workOrderId;

    /**
     * 整体工单状态 -1:已关单(投诉专员确认不是投诉) 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效
     * 问题工单状态：3:待处理 4:正在处理 6:待客户确认 7:已完成
     * 投诉工单状态：1:待审核 2:已驳回 3:待处理 4:正在处理 8.诉求执行中 9.诉求期到，投诉已生效 7:已完成（客户关单） -1:已关单(投诉专员确认不是投诉)
     */
    @ApiModelProperty(value="整体工单状态 -1:已关单(投诉专员确认不是投诉) 1:待审核 2:已驳回 3:待处理 4:正在处理 5:已撤销 6:待客户确认 7:已完成 8.诉求执行中 9.诉求期到，投诉已生效")
    private String workOrderStatus;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核时间")
    private LocalDateTime auditTime;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核人")
    private String auditUserName;

    /**
     * 审核人中文
     */
    @ApiModelProperty(value="审核人中文")
    private String auditUserFullName;

    /**
     * 审核时间
     */
    @ApiModelProperty(value="审核备注")
    private String auditRemark;

    /**
     * 审核类型：1.通过，0.驳回
     */
    @ApiModelProperty(value="审核类型：1.通过，0.驳回")
    private String auditType;
}
