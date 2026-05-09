package com.cnpc.shop.purchaseorder.dto.invoice;

import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 开票
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:40
 */
@Data
@ApiModel(value = "新增开票")
public class InvoiceAddDTO {

    /**
     * 发票金额
     */
    @ApiModelProperty(value = "发票金额")
    @NotNull(message = "发票金额不能为空")
    private BigDecimal invoiceAmount;

    /**
     * 发票类型
     */
    @ApiModelProperty(value = "发票类型")
    private String invoiceType;

    /**
     * 开票日期
     */
    @ApiModelProperty(value = "开票日期")
    @NotNull(message = "开票日期不能为空")
    private LocalDate invoicingDate;

    /**
     * 发票代码
     */
    @ApiModelProperty(value="发票代码")
    private String invoiceCode;

    /**
     * 发票号码
     */
    @ApiModelProperty(value="发票号码")
    @NotBlank(message = "发票号码不能为空")
    private String invoiceNumber;

    /**
     * 发票附件
     */
    @ApiModelProperty(value="发票附件")
    @Valid
    @Size(min = 1,message = "发票附件不能为空！")
    private List<SupportingDocument> invoiceFileList;
}
