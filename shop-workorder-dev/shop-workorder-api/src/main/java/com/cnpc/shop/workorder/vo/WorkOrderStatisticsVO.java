package com.cnpc.shop.workorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: WorkOrderStatisticsVO
 * @Author: wangyangyang
 * @Data: 2025/4/22 14:42
 * @Version 1.0
 */
@Data
public class WorkOrderStatisticsVO {


    /**
     * 全部工单数量
     */
    @ApiModelProperty(value = "全部工单数量")
    private Integer totalWorkOrders;

    /**
     * 待处理工单数量
     */
    @ApiModelProperty(value = "待处理工单数量")
    private Integer pendingWorkOrders;

    /**
     * 待确认工单数量
     */
    @ApiModelProperty(value = "待确认工单数量")
    private Integer toBeConfirmedWorkOrders;

    /**
     * 待评价工单数量
     */
    @ApiModelProperty(value = "待评价工单数量")
    private Integer toBeEvaluatedWorkOrders;


    /**
     * 正在处理工单数量
     */
    @ApiModelProperty(value = "正在处理工单数量")
    private Integer beingProcessed;

}
