package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ReviewProductionSingleVO {

    /**
     * 品类组id
     */
    @ApiModelProperty(value = "品类组id")
    private Long teamId;

    /**
     * 品类组名称
     */
    @ApiModelProperty(value = "品类组名称")
    private String teamName;

    /**
     * 计数
     */
    @ApiModelProperty(value = "计数")
    private Integer count;
}
