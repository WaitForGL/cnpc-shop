package com.cnpc.shop.purchaseorder.dto.settlement;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 结算单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "结算单")
public class SettlementAddDTO {

    /**
     * 结算单名称
     */
    @ApiModelProperty(value="结算单名称")
    @NotBlank(message = "结算单名称不能为空")
    private String settlementName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    @NotBlank(message = "供应商编码不能为空")
    private String supplierCode;

    /**
     * 税率
     */
    @ApiModelProperty(value="税率")
    @NotNull(message = "税率不能为空")
    @Min(value = 1,message = "税率数字值最小为1，例如：0.7%传后端为7")
    private Integer taxRate;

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
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierEmail;

    /**
     * 对账批次号
     */
    @ApiModelProperty(value="对账批次号")
    @NotBlank(message = "对账批次号code不能为空")
    private String reconciliationBatchCode;
}
