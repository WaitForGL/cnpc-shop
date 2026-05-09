package com.cnpc.shop.purchaseorder.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * mdm品类表
 *
 * @author lxt
 * @date 2025-09-18 15:17:55
 */
@Data
@TableName("tb_category_mdm")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "mdm品类表")
public class CategoryMdm extends Model<CategoryMdm> {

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
     * 标包
     */
    @ApiModelProperty(value="标包")
    private String standardPackage;

    /**
     * 物资分类
     */
    @ApiModelProperty(value="物资分类")
    private String prodInfoGoodsType;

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
     * 类型：1.mdm  2.mdg
     */
    @ApiModelProperty(value="类型：1.mdm  2.mdg")
    private String type;

    @ApiModelProperty("分类层级数")
    @TableField(exist = false)
    private Integer catLevel;

    @ApiModelProperty("状态(1:有效，0:无效)")
    @TableField(exist = false)
    private String state;

    @ApiModelProperty("物料类型(电商目录标识): 0生产性物资 1非生产性物资")
    @TableField(exist = false)
    private String ecommerceFlag;

}
