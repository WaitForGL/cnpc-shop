package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 供应商联系人表
 *
 * @author yangmingquan
 * @date 2025-08-05 09:28:45
 */
@Data
@TableName("tb_supplier_contact")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "供应商联系人表")
public class SupplierContact extends Model<SupplierContact> {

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
     * supplierId
     */
    @ApiModelProperty(value="supplierId")
    private String supplierId;

    /**
     * 联系人
     */
    @ApiModelProperty(value="联系人")
    private String supplierContact;

    /**
     * 联系人手机号
     */
    @ApiModelProperty(value="联系人手机号")
    private String supplierContactPhone;

    /**
     * 类型 0次要 1主要联系人
     */
    @ApiModelProperty(value="类型 0次要 1主要联系人")
    private String mainFlag;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    @TableField(exist = false)
    private String supplierName;


    /**
     * 邮箱
     */
    @ApiModelProperty(value="邮箱")
    private String email;
}
