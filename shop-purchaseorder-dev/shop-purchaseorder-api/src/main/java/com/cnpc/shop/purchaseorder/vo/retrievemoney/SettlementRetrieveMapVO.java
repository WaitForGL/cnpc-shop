package com.cnpc.shop.purchaseorder.vo.retrievemoney;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "回款单流水")
public class SettlementRetrieveMapVO {
    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 结算单Id
     */
    @ApiModelProperty(value="结算单Id")
    private Long settlementId;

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
     * 回款单Id
     */
    @ApiModelProperty(value="回款单Id")
    private Long retrieveMoneyId;

    /**
     * 回款单编码
     */
    @ApiModelProperty(value="回款单编码")
    private String retrieveMoneyCode;

    /**
     * 收款单号
     */
    @ApiModelProperty(value="收款单号")
    private String receivedRecord;

    /**
     * 回款单名称
     */
    @ApiModelProperty(value="回款单名称")
    private String retrieveMoneyName;


    /**
     * 回款金额
     */
    @ApiModelProperty(value="回款金额")
    private BigDecimal retrieveMoneyNum;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

}
