package com.cnpc.shop.standardcommodity.dto.operationbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 专家意见
 *
 * @author：wq
 * @date：2025/2/20/周四 10:19
 */
@Data
public class OperationBatchSuggestionDTO {


    /**
     * 评审批次编号
     */
    @NotBlank(message = "评审批次编号不能为空")
    @ApiModelProperty(value = "评审批次编号")
    private String evaluationBatchCode;

    @ApiModelProperty("专家名")
    @NotBlank(message = "专家名不能为空!")
    private String userName;

    @ApiModelProperty("专家意见")
    @NotBlank(message = "专家意见不能为空!")
    private String suggestion;
}
