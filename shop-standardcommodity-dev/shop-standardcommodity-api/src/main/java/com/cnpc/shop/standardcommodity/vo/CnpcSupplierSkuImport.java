package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 *
 * @author wq
 * @date 2025-12-23
 */
@Data
public class CnpcSupplierSkuImport {

    @ApiModelProperty(value = "cnpc编码")
    private String cnpcCode;

    @ApiModelProperty(value = "供应商sku信息")
    private List<SupplierSkuVO> supplierSkuList;
}
