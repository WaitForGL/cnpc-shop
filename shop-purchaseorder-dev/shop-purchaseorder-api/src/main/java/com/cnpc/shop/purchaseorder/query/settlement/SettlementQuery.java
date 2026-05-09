package com.cnpc.shop.purchaseorder.query.settlement;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "结算单")
public class SettlementQuery {

    /**
     * 结算单Id集合
     */
    @ApiModelProperty(value="结算单Id集合")
    private List<Long> settlementIds;

    /**
     * 结算单编码
     */
    @ApiModelProperty(value="结算单编码")
    private String settlementCode;

    /**
     * 结算单名称
     */
    @ApiModelProperty(value="结算单名称")
    private String settlementName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value="对账批次号")
    private String reconciliationBatchCode;

    /**
     * 对账批名称
     */
    @ApiModelProperty(value="对账批名称")
    private String reconciliationBatchName;

    /**
     * 回款状态
     */
    @ApiModelProperty(value="回款状态")
    private String retrieveMoneyStatus;

    /**
     * 开票状态
     */
    @ApiModelProperty(value="开票状态")
    private String invoicingStatus;

    /**
     * 开票状态
     */
    @ApiModelProperty(value="开票状态")
    private List<String> eqInvoicingStatuses;

    /**
     * 创建时间开始
     */
    @ApiModelProperty(value="创建时间开始")
    private LocalDateTime createdTimeStart;

    /**
     * 创建时间结束
     */
    @ApiModelProperty(value="创建时间结束")
    private LocalDateTime createdTimeEnd;

    /**
     * 到账日期开始
     */
    @ApiModelProperty(value="到账日期开始")
    private LocalDate retrieveTimeStart;

    /**
     * 到账日期结束
     */
    @ApiModelProperty(value="到账日期结束")
    private LocalDate retrieveTimeEnd;

    /**
     * 开票申请时间开始
     */
    @ApiModelProperty(value="开票申请时间开始")
    private LocalDate invoicingApplyTimeStart;

    /**
     * 开票申请时间结束
     */
    @ApiModelProperty(value="开票申请时间结束")
    private LocalDate invoicingApplyTimeEnd;

    /**
     * 提交开票状态【0未提、1已提】
     */
    @ApiModelProperty(value="提交开票状态【0未提、1已提】")
    private String applyInvoiceStatus;

    @ApiModelProperty(value="排序数组")
    private List<OrderItem> sortColumns = new ArrayList<>();

    /**
     * 开票日期开始
     */
    @ApiModelProperty(value = "开票日期开始")
    private LocalDate invoicingDateStart;

    /**
     * 开票日期结束
     */
    @ApiModelProperty(value = "开票日期结束")
    private LocalDate invoicingDateEnd;

    /**
     * 查询尾差
     */
    @ApiModelProperty(value = "查询尾差")
    private Boolean tailDifferenceQuery;

}
