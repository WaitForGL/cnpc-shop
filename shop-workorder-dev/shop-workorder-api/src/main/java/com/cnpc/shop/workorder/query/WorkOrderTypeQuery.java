package com.cnpc.shop.workorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @title: WorkOrderTypeQuery
 * @Author: wangyangyang
 * @Data: 2025/4/21 16:52
 * @Version 1.0
 */
@Data
public class WorkOrderTypeQuery {

    /**
     * 工单类别名称
     */
    @ApiModelProperty(value="工单类别名称")
    private String typeName;

}
