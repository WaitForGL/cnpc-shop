package com.cnpc.shop.standardcommodity.dto.operationbatch;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName SendBackBatchDTO
 * @Description 批次驳回dto
 * @Author liu2Yuan
 * @Date 2025/3/4 17:07
 */
@Setter
@Getter
@ToString
public class SendBackBatchDTO {

    /**
     * 批次id
     */
    @ApiModelProperty(value = "批次id")
    private String batchId;

    /**
     * 驳回原因
     */
    @ApiModelProperty(value="驳回原因")
    private String rejectionReason;
}
