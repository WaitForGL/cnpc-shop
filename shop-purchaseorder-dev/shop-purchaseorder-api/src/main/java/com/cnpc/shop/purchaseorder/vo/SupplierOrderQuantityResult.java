package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Created by zjw
 * @description  供应商订单数量
 * @date Created in 2025/8/1 9:51
 */
@Data
public class SupplierOrderQuantityResult {
    /**
     * 供应商名称
     */
    @ApiModelProperty("供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @ApiModelProperty("供应商编码")
    private String supplierCode;

    /**
     * 数量
     */
    @ApiModelProperty(value = "数量")
    private Integer quantity;
}