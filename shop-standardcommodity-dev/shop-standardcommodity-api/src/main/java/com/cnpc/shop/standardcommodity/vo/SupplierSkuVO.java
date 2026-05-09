package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author wq
 * @date 2025-12-23
 */
@Data
public class SupplierSkuVO {

    @ApiModelProperty(value = "供应商商品编码")
    private String supplierSku;

    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
}
