package com.cnpc.shop.purchaseorder.dto.invoice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "申请开票入参")
public class ApplyInvoiceBatchDTO {

    /**
     * 申请发票金额
     */
    @ApiModelProperty(value="申请列表")
    @NotEmpty(message = "申请列表不能为空!")
    @Valid
    private List<ApplyInvoiceDTO> applyInvoiceDTOList;
}
