package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author wq
 * @date 2025-12-18
 */
@Data
public class SubmittingUnitVO {

    @ApiModelProperty("提报单位名称")
    private String submitUnitName;

    @ApiModelProperty("提报单位编码")
    private String submitUnitCode;
}
