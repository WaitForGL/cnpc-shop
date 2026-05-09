package com.cnpc.shop.mdgcode.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 属性特征
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@Data
@TableName("tb_mdg_attributive_value")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "属性特征值")
public class AttributiveValue extends Model<AttributiveValue> {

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
    @ApiModelProperty(value="联系人主键")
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
     * 属性特征编码
     */
    @ApiModelProperty(value="属性特征编码")
    private String attrCode;

    /**
     * 属性值
     */
    @ApiModelProperty(value="属性值")
    private String attrValue;

    /**
     * 属性值描述zh
     */
    @ApiModelProperty(value="属性值描述zh")
    private String attrValueDescriptionZh;

    /**
     * 属性值描述
     */
    @ApiModelProperty(value="属性值描述en")
    private String attrValueDescriptionEn;

    /**
     * 属性值说明
     */
    @ApiModelProperty(value="属性值说明")
    private String attrValueExplain;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 停用标识 0停用 1启用
     */
    @ApiModelProperty(value="停用标识 0停用 1启用")
    private String enable;

}
