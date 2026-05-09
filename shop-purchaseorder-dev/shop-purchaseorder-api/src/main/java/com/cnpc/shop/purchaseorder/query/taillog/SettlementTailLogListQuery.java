package com.cnpc.shop.purchaseorder.query.taillog;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 结算单尾差调整记录入参
 *
 * @author yangmingquan
 * @date 2025-09-02 15:22:23
 */
@Data
@ApiModel(value = "结算单尾差调整记录入参")
public class SettlementTailLogListQuery {

    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    private Long id;

    /**
     * 结算单id
     */
    @ApiModelProperty(value="结算单id")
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
     * 供应商code
     */
    @ApiModelProperty(value="供应商code")
    private String supplierCode;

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
}
