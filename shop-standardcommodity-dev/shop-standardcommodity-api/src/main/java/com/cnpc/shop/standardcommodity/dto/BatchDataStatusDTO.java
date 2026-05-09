package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gongzhenhuan
 * @date 2025-02-19
 */
@Data
public class BatchDataStatusDTO {
    /**
     * 批次序号
     */
    @ApiModelProperty(value="批次序号")
    private String batchCode;

    /**
     * 审核状态
     */
    @ApiModelProperty(value="审核状态")
    private String submitState;

    /**
     * 计数
     */
    @ApiModelProperty(value = "计数")
    private String count;
}
