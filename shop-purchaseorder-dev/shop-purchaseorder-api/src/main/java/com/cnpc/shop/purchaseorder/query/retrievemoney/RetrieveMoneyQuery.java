package com.cnpc.shop.purchaseorder.query.retrievemoney;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "回款单新增")
public class RetrieveMoneyQuery {

    /**
     * 回款单编码
     */
    @ApiModelProperty(value="回款单编码")
    private String retrieveMoneyCode;

    /**
     * 回款单名称
     */
    @ApiModelProperty(value="回款单名称")
    private String retrieveMoneyName;

    /**
     * 供应商code
     */
    @ApiModelProperty(value="供应商code")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 收款单号
     */
    @ApiModelProperty(value="收款单号")
    private String receivedRecord;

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
}
