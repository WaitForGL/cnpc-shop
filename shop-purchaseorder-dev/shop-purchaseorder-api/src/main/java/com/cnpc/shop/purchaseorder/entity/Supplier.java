package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Data
@TableName("tb_supplier")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "供应商表")
public class Supplier extends Model<Supplier> {

    private static final long serialVersionUID = 1L;

    
    /**
     * 删除标识
     */
    @TableLogic
    @ApiModelProperty(value="删除标识")
    private Integer delFlag;

    /**
     * 乐观锁
     */
    @Version
    @ApiModelProperty(value="乐观锁")
    private Integer revision;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建人")
    private String createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value="更新人")
    private String updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE, update = "now()")
    @ApiModelProperty(value="更新时间")
    private LocalDateTime updatedTime;

    /**
     * 主键Id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键Id")
    private String id;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value="租户id",hidden=true)
    private Integer tenantId;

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

}
