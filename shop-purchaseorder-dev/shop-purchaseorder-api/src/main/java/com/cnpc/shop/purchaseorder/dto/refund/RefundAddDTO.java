package com.cnpc.shop.purchaseorder.dto.refund;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 退款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Data
@ApiModel(value = "退款单")
public class RefundAddDTO{

    /**
     * 退款单Id
     */
    @ApiModelProperty(value="退款单Id")
    private Long refundId;

    /**
     * 退款单编码
     */
    @ApiModelProperty(value="退款单编码")
    private String refundCode;

    /**
     * 退款单名称
     */
    @ApiModelProperty(value="退款单名称")
    @NotBlank(message = "退款单名称不能为空!")
    private String refundName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    @NotBlank(message = "供应商编码不能为空!")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    @NotBlank(message = "供应商名称不能为空!")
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

    /**
     * 退款总金额
     */
    @ApiModelProperty(value="退款总金额")
    private BigDecimal refundTotalAmount;

    /**
     * 结算单编码
     */
    @NotBlank(message = "结算单编码不能为空!")
    @ApiModelProperty(value="结算单编码")
    private String settlementCode;

    /**
     * 结算单id
     */
    @NotBlank(message = "结算单id不能为空!")
    @ApiModelProperty(value="结算单id")
    private String settlementId;

    /**
     * 退款详情
     */
    @ApiModelProperty(value="退款详情")
    @Valid
    @Size(min = 1,message = "退款明细不能为空")
    private List<RefundDetailsAddDTO> details;
}
