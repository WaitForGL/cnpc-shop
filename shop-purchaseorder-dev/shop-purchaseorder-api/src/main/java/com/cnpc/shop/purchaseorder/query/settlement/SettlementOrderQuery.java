package com.cnpc.shop.purchaseorder.query.settlement;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 结算单订单查询
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "结算单订单查询")
public class SettlementOrderQuery {

    @ApiModelProperty(value="结算单Id")
    @NotNull(message = "结算单Id不能为空！")
    private Long settlementId;

    /**
     * 订单Id集合
     */
    @ApiModelProperty(value="订单Id集合")
    private List<Long> purchaseOrderIds;

    @ApiModelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    @ApiModelProperty(value = "行项目号")
    private String lineItemNo;

    @ApiModelProperty(value="物料描述")
    private String materialDescription;

}
