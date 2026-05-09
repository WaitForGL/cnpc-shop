package com.cnpc.shop.purchaseorder.dto.invoice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 开发票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Data
@ApiModel(value = "开发票")
public class IssueInvoiceDTO {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    @NotNull(message = "主键不能为空")
    private Long invoiceApplyId;

    /**
     * 发票列表
     */
    @ApiModelProperty(value="发票列表")
    @Valid
    @NotEmpty(message = "发票列表不能为空！")
    private List<InvoiceAddDTO> invoiceAddList;

}
