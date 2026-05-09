package com.cnpc.shop.standardcommodity.dto.adjustneedrequest;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/8/14 18:09
 * @description: 补充A码、26码dto
 */
@Getter
@Setter
@ToString
public class AdjustRequestMakeUpCodeDTO {

    @ApiModelProperty(value = "提报需求主键id")
    private String id;

    @ApiModelProperty(value = "26码")
    private String mdmCode;

    /**
     * cnpc商品编码
     */
    @ApiModelProperty(value = "cnpc商品编码")
    private String cnpcProductCode;

    @ApiModelProperty(value = "A码")
    private String alphaCode;

    @ApiModelProperty(value = "补充A码26码标识 0无需调整 1待调整")
    private String adjustFlag;

    @ApiModelProperty(value="暂不上架标记 0正常 1暂不上架")
    private String temporarilyNotShelf;
}
