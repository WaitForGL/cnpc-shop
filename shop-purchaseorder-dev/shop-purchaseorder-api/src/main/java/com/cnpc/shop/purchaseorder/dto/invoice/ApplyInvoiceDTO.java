package com.cnpc.shop.purchaseorder.dto.invoice;

import com.cnpc.shop.purchaseorder.vo.SupportingDocument;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 回款单
 *
 * @author yangmingquan
 * @date 2025-08-05 09:26:30
 */
@Data
@ApiModel(value = "申请开票入参")
public class ApplyInvoiceDTO {

    /**
     * 申请发票金额
     */
    @ApiModelProperty(value="申请发票金额")
    @NotNull(message = "申请发票金额不能为空!")
    private BigDecimal applyInvoiceAmount;

    /**
     * 供应商code
     */
    @ApiModelProperty(value = "供应商code")
    @NotBlank(message = "供应商code不能为空")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value = "供应商名称")
    @NotBlank(message = "供应商名称不能为空")
    private String supplierName;

    /**
     * 结算单Id
     */
    @ApiModelProperty(value = "结算单Id")
    @NotNull(message = "结算单Id不能为空")
    private Long settlementId;

    /**
     * 供应商联系人
     */
    @ApiModelProperty(value = "供应商联系人")
    private String supplierContact;

    /**
     * 供应商联系人手机号
     */
    @ApiModelProperty(value = "供应商联系人手机号")
    private String supplierContactPhone;

    /**
     * 供应商联系人邮箱
     */
    @ApiModelProperty(value = "供应商联系人邮箱")
    private String supplierEmail;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 上传文件附件对象列表
     */
    @ApiModelProperty(value = "上传文件附件对象列表")
    private List<SupportingDocument> applyFileUrlList;
}
