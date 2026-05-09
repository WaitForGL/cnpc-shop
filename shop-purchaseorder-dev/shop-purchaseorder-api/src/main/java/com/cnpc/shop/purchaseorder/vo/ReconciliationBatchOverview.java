package com.cnpc.shop.purchaseorder.vo;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 对账批次表概览
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "对账批次表概览")
public class ReconciliationBatchOverview {

    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    private Long id;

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

    @ApiModelProperty(value = "全部")
    private BigDecimal totalCount;

    /**
     * 交易额
     */
    @ApiModelProperty(value = "交易额")
    private BigDecimal totalOrderAmount;

    /**
     * 交易费
     */
    @ApiModelProperty(value = "交易费")
    private BigDecimal tradingFee;

    /**
     * 应收数量
     */
    @ApiModelProperty(value="应收数量")
    private BigDecimal receivableQuantity;

    /**
     * 售后数量
     */
    @ApiModelProperty(value="售后数量")
    private BigDecimal afterSaleQuantity;

    /**
     * 未反馈
     */
    @ApiModelProperty(value="未反馈")
    private BigDecimal noFeedbackQuantity;

    /**
     * 争议数量
     */
    @ApiModelProperty(value="争议数量待处理")
    private BigDecimal disputeQuantityPending;

    /**
     * 争议数量
     */
    @ApiModelProperty(value="争议数量待提交")
    private BigDecimal disputeQuantityUnSubmit;

    /**
     * 人工取消待审核
     */
    @ApiModelProperty(value="人工取消待审核")
    private BigDecimal cancelQuantityPending;

    /**
     * 取消数量
     */
    @ApiModelProperty(value="取消数量初审通过")
    private BigDecimal cancelQuantityFirstPass;

    /**
     * 取消数量
     */
    @ApiModelProperty(value="取消数量复审通过")
    private BigDecimal cancelQuantityReviewPass;


}
