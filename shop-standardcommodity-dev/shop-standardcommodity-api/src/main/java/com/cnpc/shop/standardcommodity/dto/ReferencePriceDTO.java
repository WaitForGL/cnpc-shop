package com.cnpc.shop.standardcommodity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author Created by liu2Yuan
 * @description  参考结果DTO
 * @date Created in 2024/12/13 16:16
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class ReferencePriceDTO {

    /**
     * mdm品名编码
     */
    @ApiModelProperty(value = "mdm品名编码")
    private String mdmCatCode;

    /**
     * mdg品名编码
     */
    @ApiModelProperty(value = "mdg品名编码")
    private String mdgCatCode;

    /**
     * 第三方来源 jd taobao
     */
    @ApiModelProperty(value = "第三方来源 jd taobao")
    private String thirdPartySource;

    /**
     * 参考价格
     */
    @ApiModelProperty(value = "参考价格")
    private BigDecimal productPrice;
}
