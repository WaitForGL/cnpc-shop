package com.cnpc.shop.purchaseorder.dto.retrievemoney;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "分配回款单")
public class AllocationRetrieveMoneyDTO{

    @ApiModelProperty(value="结算单Id")
    @NotNull(message = "结算单Id不能为空!")
    private Long settlementId;

    @ApiModelProperty(value="回款单分配关联关系")
    @Size(min = 1, message = "回款单分配关联关系不能为空!")
    @Valid
    private List<SettlementRetrieveMapDTO> list;
}
