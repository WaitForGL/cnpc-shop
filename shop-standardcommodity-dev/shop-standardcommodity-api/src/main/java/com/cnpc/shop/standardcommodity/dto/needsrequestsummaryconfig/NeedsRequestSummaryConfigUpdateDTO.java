package com.cnpc.shop.standardcommodity.dto.needsrequestsummaryconfig;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 商品信息聚合配置表
 *
 * @author yangmingquan
 * @date 2025-01-07 09:02:57
 */
@Data
@ApiModel(value = "商品信息聚合配置表")
public class NeedsRequestSummaryConfigUpdateDTO{

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    @NotNull(message = "主键不能为空")
    private Long id;

    /**
     * 状态（0关闭 1打开）
     */
    @ApiModelProperty(value="状态（0关闭 1打开）")
    @NotBlank(message = "状态不能为空!")
    private String status;

}
