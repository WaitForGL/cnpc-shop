package com.cnpc.shop.purchaseorder.dto.settlement;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 尾差调整入参
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "尾差调整入参")
public class UpdateTailDifferenceDTO {

    /**
     * 结算单名称
     */
    @ApiModelProperty(value="结算单Id")
    @NotNull(message = "结算单Id不能为空")
    private Long settlementId;

    /**
     * 尾差金额
     */
    @ApiModelProperty(value="尾差金额")
    @NotNull(message = "尾差金额不能为空")
    private BigDecimal tailDifference;
}
