package com.cnpc.shop.purchaseorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author liu2Yuan
 * @date 2025/8/5 10:59
 * @description: 供应商查询条件
 */
@Getter
@Setter
@ToString
public class SupplierPageQuery {

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商类型
     */
    @ApiModelProperty(value="供应商类型")
    private String supplierType;
}
