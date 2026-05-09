package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author wq
 * @date 2025-11-29
 */
@Data
public class PublicityProveVO {

    @ApiModelProperty(value = "公示证明url")
    private String publicityProveUrl;

     /**
     * 公示证明url
     */
    @ApiModelProperty(value = "公示证明名称")
    private String publicityProveName;
}
