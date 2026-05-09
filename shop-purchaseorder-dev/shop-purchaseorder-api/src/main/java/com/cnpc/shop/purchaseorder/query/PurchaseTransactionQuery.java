package com.cnpc.shop.purchaseorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
@Data
public class PurchaseTransactionQuery {

    @ApiModelProperty(value = "查询月份 yyyy-MM")
    private String queryMonth;
}
