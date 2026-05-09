package com.cnpc.shop.purchaseorder.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 *
 * @author wq
 * @date 2025-12-12
 */
@Data
public class PurchaseTransactionVO {

    @ApiModelProperty(value = "所属板块")
    private String platName;

    @ApiModelProperty(value = "采购单位")
    private String purchasingUnit;

    @ApiModelProperty(value = "交易金额")
    private BigDecimal txnAmt;

    @ApiModelProperty(value = "累计交易总额")
    private BigDecimal totalAmt;

    @ApiModelProperty(value = "用户数量")
    private BigDecimal userCount;
}
