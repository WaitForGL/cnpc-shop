package com.cnpc.shop.purchaseorder.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gongzhenhuan
 */
@Data
public class CnpcSupplierSkuDTO {
    /**
     * cnpc编码
     */
    @ApiModelProperty(value="cnpc编码")
    private String cnpcCode;
    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;
    /**
     * 第三方商品编码
     */
    @ApiModelProperty(value="第三方商品编码")
    private String supplierSku;
}
