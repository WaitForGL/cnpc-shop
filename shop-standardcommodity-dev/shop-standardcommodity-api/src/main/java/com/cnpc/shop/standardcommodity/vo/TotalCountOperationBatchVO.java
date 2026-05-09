package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 报审批次统计
 *
 * @author：wq
 * @date：2025/2/21/周五 15:24
 */
@Data
public class TotalCountOperationBatchVO {

    @ApiModelProperty("数量")
    private int num;

    @ApiModelProperty("评审批次编号")
    private String evaluationBatchCode;

    @ApiModelProperty("提交状态")
    private String submitState;

    @ApiModelProperty("评审状态")
    private String evaluationState;
}
