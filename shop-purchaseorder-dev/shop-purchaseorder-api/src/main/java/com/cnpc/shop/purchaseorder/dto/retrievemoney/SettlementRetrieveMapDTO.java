package com.cnpc.shop.purchaseorder.dto.retrievemoney;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 分配回款单关系入参
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "分配回款单关系入参")
public class SettlementRetrieveMapDTO {

    @ApiModelProperty(value="回款金额")
    @NotNull(message = "回款金额不能为空!")
    private BigDecimal retrieveMoneyNum;

    @ApiModelProperty(value="回款单Id")
    @NotNull(message = "回款单Id不能为空!")
    private Long retrieveMoneyId;

}
