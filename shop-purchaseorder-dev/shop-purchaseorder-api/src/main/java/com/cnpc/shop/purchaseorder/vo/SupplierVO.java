package com.cnpc.shop.purchaseorder.vo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.cnpc.shop.purchaseorder.entity.SupplierContact;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/8/5 10:17
 * @description: 供应商VO
 */
@Getter
@Setter
@ToString
public class SupplierVO {

    /**
     * 主键Id
     */
    @ApiModelProperty(value="主键Id")
    private String id;

    /**
     * 创建人
     */
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建人名称
     */
    @ApiModelProperty(value="创建人名称")
    private String createdByName;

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
     * 供应商名称简写
     */
    @ApiModelProperty(value="供应商名称简写")
    private String supplierNameAbbreviation;

    /**
     * 供应商英文简写
     */
    @ApiModelProperty(value="供应商英文简写")
    private String enAbbreviation;

    /**
     * 是否内部供应商
     */
    @ApiModelProperty(value="是否内部供应商")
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
