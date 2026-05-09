package com.cnpc.shop.purchaseorder.vo.settlement;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.enums.poi.BorderStyleEnum;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import com.alibaba.excel.enums.poi.VerticalAlignmentEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "结算单")
@ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER,verticalAlignment = VerticalAlignmentEnum.CENTER,
        borderLeft = BorderStyleEnum.THIN,borderRight = BorderStyleEnum.THIN,borderTop = BorderStyleEnum.THIN,borderBottom = BorderStyleEnum.THIN )
public class SettlementAndInvoiceExport {

    /**
     * 结算单编码
     */
    @ApiModelProperty(value = "结算单编码")
    @ExcelProperty(value = "结算单编码")
    private String settlementCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value = "供应商名称")
    @ExcelProperty(value = "供应商名称")
    private String supplierName;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value = "对账批次号")
    @ExcelProperty(value = "对账批次号")
    private String reconciliationBatchCode;

    /**
     * 对账批名称
     */
    @ApiModelProperty(value = "对账批名称")
    @ExcelProperty(value = "对账批次名称")
    private String reconciliationBatchName;

    /**
     * 应收金额
     */
    @ApiModelProperty(value = "应收金额")
    @ExcelProperty(value = "应收金额")
    private BigDecimal amountReceivable;

    /**
     * 到账金额
     */
    @ApiModelProperty(value = "到账金额")
    @ExcelProperty(value = "到账金额")
    private BigDecimal retrieveMoneyTotal;

    /**
     * 尾差金额
     */
    @ApiModelProperty(value = "尾差金额")
    @ExcelProperty(value = "尾差金额")
    private BigDecimal tailDifference;

    /**
     * 申请开票金额
     */
    @ApiModelProperty(value = "申请开票金额")
    @ExcelProperty(value = "申请开票金额")
    private BigDecimal applyInvoiceAmount;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    @ExcelProperty(value = "备注")
    private String remark;

    /**
     * 提交人
     */
    @ApiModelProperty(value = "提交人")
    @ExcelProperty(value = "提交人")
    private String applyUserFullName;

    /**
     * 提交开票日期
     */
    @ApiModelProperty(value = "提交开票日期")
    @ExcelProperty(value = "提交开票日期")
    private String invoicingApplyTimeStr;

    /**
     * 开票金额
     */
    @ApiModelProperty(value = "开票金额")
    @ExcelProperty(value = "开票金额")
    private BigDecimal invoiceMoneyNum;

    /**
     * 开票日期
     */
    @ApiModelProperty(value = "开票日期")
    @ExcelProperty(value = "开票日期")
    private String invoicingDateStr;

    /**
     * 发票号
     */
    @ApiModelProperty(value = "发票号")
    @ExcelProperty(value = "发票号")
    private String invoiceNumber;

    /**
     * 开票人
     */
    @ApiModelProperty(value = "开票人")
    @ExcelProperty(value = "开票人")
    private String invoiceUserFullName;
}
