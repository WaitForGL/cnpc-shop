package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 类注释
 *
 * @author：wq
 * @date：2025/2/20/周四 10:19
 */
@Data
public class OperationBatchDetailDTO {

    @ApiModelProperty("批次Id")
    private Long id;

    @ApiModelProperty("商品Id")
    private Long requestId;

    @ApiModelProperty("疑义原因")
    private String evaluationRemark;

    @ApiModelProperty("是否存疑,1-通过 2-存疑")
    private String evaluationState;

    @ApiModelProperty("批次Id列表")
    private List<Long> ids;

}
