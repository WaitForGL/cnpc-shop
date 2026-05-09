package com.cnpc.shop.mdgcode.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author gongzhenhuan
 */
@Data
public class MdgDiscountRateDTO {

    /**
     * 联系人主键
     */
    @ApiModelProperty(value="主键")
    private String id;

    /**
     * 折扣率
     */
    @ApiModelProperty(value="折扣率")
    private BigDecimal discountRate;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @ApiModelProperty(value="品类名称")
    private String catName;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;
}
