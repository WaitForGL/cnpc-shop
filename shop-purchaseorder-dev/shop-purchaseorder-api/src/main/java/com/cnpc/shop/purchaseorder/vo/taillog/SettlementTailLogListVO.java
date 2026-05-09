package com.cnpc.shop.purchaseorder.vo.taillog;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单尾差调整记录
 *
 * @author yangmingquan
 * @date 2025-09-02 15:22:23
 */
@Data
@ApiModel(value = "结算单尾差调整记录")
public class SettlementTailLogListVO {

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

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
     * 尾差金额
     */
    @ApiModelProperty(value="尾差金额")
    private BigDecimal tailDifference;

    /**
     * 应收金额
     */
    @ApiModelProperty(value="应收金额")
    private BigDecimal amountReceivable;

    /**
     * 回款金额
     */
    @ApiModelProperty(value="回款金额")
    private BigDecimal retrieveMoneyTotal;

    /**
     * 创建人姓名
     */
    @ApiModelProperty(value="创建人姓名")
    private String createdByFullName;

    /**
     * 更新人姓名
     */
    @ApiModelProperty(value="更新人姓名")
    private String updatedByFullName;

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
     * 供应商联系人
     */
    @ApiModelProperty(value="供应商联系人")
    private String supplierContact;

    /**
     * 供应商联系人手机号
     */
    @ApiModelProperty(value="供应商联系人手机号")
    private String supplierContactPhone;

}
