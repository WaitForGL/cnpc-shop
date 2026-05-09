package com.cnpc.shop.workorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: WorkOrderStatisticsDTO
 * @Author: wangyangyang
 * @Data: 2025/4/22 14:40
 * @Version 1.0
 */
@Data
public class WorkOrderStatisticsDTO {

    /**
     * 工单类型1：问题 2：投诉
     */
    @ApiModelProperty(value="工单类型1：问题 2：投诉")
    private String orderType;

    /**
     * 关联负责工程师
     */
    @ApiModelProperty(value="关联负责工程师")
    private String engineerUsername;

    /**
     * 服务单类型
     */
    @ApiModelProperty(value="服务单类型")
    private String serviceOrderType;
}
