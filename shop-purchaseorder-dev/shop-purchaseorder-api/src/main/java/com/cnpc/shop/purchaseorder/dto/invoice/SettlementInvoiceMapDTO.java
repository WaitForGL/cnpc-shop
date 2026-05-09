package com.cnpc.shop.purchaseorder.dto.invoice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Data
@ApiModel(value = "开票关联关系")
public class SettlementInvoiceMapDTO {

    @ApiModelProperty(value="结算单Id")
    @NotNull(message = "结算单Id不能为空")
    private Long settlementId;

    @ApiModelProperty(value="开票金额")
    @NotNull(message = "开票金额不能为空")
    private BigDecimal invoiceMoneyNum;

}
