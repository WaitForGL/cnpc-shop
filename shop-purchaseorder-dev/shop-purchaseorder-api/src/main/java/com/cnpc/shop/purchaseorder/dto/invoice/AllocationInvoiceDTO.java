package com.cnpc.shop.purchaseorder.dto.invoice;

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
@ApiModel(value = "分配发票")
public class AllocationInvoiceDTO {

    @ApiModelProperty(value="发票Id")
    @NotNull(message = "发票Id不能为空!")
    private Long invoiceId;

    @ApiModelProperty(value="发票关联关系")
    @Size(min = 1, message = "发票关联关系不能为空!")
    @Valid
    private List<SettlementInvoiceMapDTO> mapList;
}
