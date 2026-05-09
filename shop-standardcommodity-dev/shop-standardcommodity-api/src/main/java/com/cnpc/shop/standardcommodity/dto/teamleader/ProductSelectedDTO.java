package com.cnpc.shop.standardcommodity.dto.teamleader;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * &#064;title:  ProductSelectedDTO
 * @author  wangyangyang
 * @data  2025/2/20 9:23
 * @version  1.0
 */
@Data
public class ProductSelectedDTO {

    /**
     * 调价商品id
     */
    @NotNull(message = "调价商品Id不能为空")
    @ApiModelProperty(value = "调价商品id")
    private Long auditReferencePriceId;

    /**
     * 提报商品id
     */
    @NotNull(message = "提报商品id不能为空")
    @ApiModelProperty(value = "提报商品id")
    private Long needRequestId;
}
