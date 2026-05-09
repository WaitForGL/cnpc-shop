package com.cnpc.shop.standardcommodity.dto.operationbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * 专家意见
 *
 * @author：wq
 * @date：2025/2/20/周四 10:19
 */
@Data
public class OperationBatchEvaluationTimeDTO {
    /**
     * 批次Id不能为空
     */
    @ApiModelProperty(value = "批次Id不能为空")
    @NotNull(message = "批次Id不能为空")
    private Long id;


    @ApiModelProperty("评审时间")
    @NotNull(message = "评审时间不能为空!")
    private LocalDateTime evaluationTime;

}
