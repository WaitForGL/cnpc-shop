package com.cnpc.shop.purchaseorder.dto;

import com.cnpc.shop.purchaseorder.entity.SupplierContact;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/8/5 10:17
 * @description: 供应商dto
 */
@Getter
@Setter
@ToString
public class SupplierDTO {

    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    private String id;

    /**
     * 供应商编码
     */
    @NotBlank(message = "供应商编码不能为空！")
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @NotBlank(message = "供应商名称不能为空！")
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商名称简写
     */
    @ApiModelProperty(value="供应商名称简写")
    private String supplierNameAbbreviation;

    /**
     * 供应商英文简写
     */
    @NotBlank(message = "供应商英文简写不能为空！")
    @ApiModelProperty(value="供应商英文简写")
    private String enAbbreviation;

    /**
     * 是否内部供应商
     */
    @ApiModelProperty(value="是否内部供应商 0否 1是")
    private String isInternalSupplier;

    /**
     * 供应商等级
     */
    @ApiModelProperty(value="供应商等级")
    private String supplierLevel;

    /**
     * 供应商类型
     */
    @ApiModelProperty(value="供应商类型")
    private String supplierType;

    /**
     * 社会信用代码
     */
    @ApiModelProperty(value="社会信用代码")
    private String socialCreditCode;

    /**
     * 供应商联系人列表
     */
    @ApiModelProperty(value = "供应商联系人列表")
    private List<SupplierContact> contactList;
}
