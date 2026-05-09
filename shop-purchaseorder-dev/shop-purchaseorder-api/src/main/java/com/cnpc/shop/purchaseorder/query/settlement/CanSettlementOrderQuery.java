package com.cnpc.shop.purchaseorder.query.settlement;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * 结算单订单查询
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "可以添加结算单订单查询")
public class CanSettlementOrderQuery {

    @ApiModelProperty(value="对账批次Code")
    @NotBlank(message = "对账批次Code不能为空！")
    private String reconciliationBatchCode;

    @ApiModelProperty(value="订单对账状态")
    private String reconciliationStatus;

    @ApiModelProperty(value = "订单确认日期")
    private LocalDateTime orderConfirmationDateStart;

    @ApiModelProperty(value = "订单确认日期")
    private LocalDateTime orderConfirmationDateEnd;

    @ApiModelProperty(value = "订单创建日期开始")
    private LocalDateTime orderCreationDateStart;

    @ApiModelProperty(value = "订单创建日期结束")
    private LocalDateTime orderCreationDateEnd;

    @ApiModelProperty(value = "物料编码")
    private String materialCode;

    @ApiModelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    @ApiModelProperty(value = "地区公司名称")
    private String regionCompanyName;

    @ApiModelProperty(value = "内部组织名称")
    private String internalOrganizationName;

    @ApiModelProperty(value = "创建人")
    private String creator;

}
