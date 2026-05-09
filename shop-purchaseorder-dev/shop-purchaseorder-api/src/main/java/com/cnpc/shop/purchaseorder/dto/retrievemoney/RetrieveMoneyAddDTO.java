package com.cnpc.shop.purchaseorder.dto.retrievemoney;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "回款单新增")
public class RetrieveMoneyAddDTO {

//    /**
//     * 回款单编码
//     */
//    @ApiModelProperty(value="回款单编码")
//    @NotBlank(message = "回款单编码不能为空!")
//    private String retrieveMoneyCode;

    /**
     * 回款单名称
     */
    @ApiModelProperty(value="回款单名称")
    @NotBlank(message = "回款单名称不能为空!")
    private String retrieveMoneyName;

    /**
     * 供应商code
     */
    @ApiModelProperty(value="供应商code")
    @NotBlank(message = "供应商code不能为空!")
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
     * 收款金额
     */
    @ApiModelProperty(value="收款金额")
    @NotNull(message = "收款金额不能为空!")
    private BigDecimal receivedAmount;

    /**
     * 收款单号
     */
    @ApiModelProperty(value="收款单号")
    @NotBlank(message = "收款单号不能为空!")
    private String receivedRecord;

    /**
     * 到账日期
     */
    @ApiModelProperty(value="到账日期")
    @NotNull(message = "到账日期不能为空!")
    private LocalDate retrieveTime;
}
