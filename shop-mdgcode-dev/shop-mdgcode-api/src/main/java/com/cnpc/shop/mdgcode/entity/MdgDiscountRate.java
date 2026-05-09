package com.cnpc.shop.mdgcode.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * mdg分类折扣率映射表
 *
 * @author yangmingquan
 * @date 2025-12-25 11:18:03
 */
@Data
@TableName("tb_mdg_discount_rate")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "mdg分类折扣率映射表")
public class MdgDiscountRate extends Model<MdgDiscountRate> {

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
     * 联系人主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value="主键")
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
     * 折扣率
     */
    @ApiModelProperty(value="折扣率")
    private BigDecimal discountRate;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 品类名称
     */
    @ApiModelProperty(value="品类名称")
    private String catName;

    /**
     * 供应商名称
     */
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 供应商编码
     */
    @ApiModelProperty(value="供应商编码")
    private String supplierCode;

}
