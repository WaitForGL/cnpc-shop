package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 调价-采购申请关联mdg特性表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@TableName("tb_adjust_needs_request_mdg_attr")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "调价-采购申请关联mdg特性表")
public class AdjustNeedsRequestMdgAttr extends Model<AdjustNeedsRequestMdgAttr> {

    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value = "乐观锁")
    @Version
    private Integer revision;

    /**
     * 属性特征编码
     */
    @ApiModelProperty(value="属性特征编码")
    private String attrCode;

    /**
     * 特征名称
     */
    @ApiModelProperty(value="特征名称")
    private String attrName;

    /**
     * 属性值
     */
    @ApiModelProperty(value="属性值")
    private String attrValue;

    /**
     * 属性值描述en
     */
    @ApiModelProperty(value="属性值描述en")
    private String attrValueDescriptionEn;

    /**
     * 属性值描述zh
     */
    @ApiModelProperty(value="属性值描述zh")
    private String attrValueDescriptionZh;

    /**
     * 属性特征级数
     */
    @ApiModelProperty(value="属性特征级数")
    private Integer attrLevel;

    /**
     * 品类编码
     */
    @ApiModelProperty(value="品类编码")
    private String catCode;

    /**
     * 运营人员mdg其他备注
     */
    @ApiModelProperty(value="运营人员mdg其他备注")
    private String mdgOperationRemark;

    /**
     * 标识 0停用、不等于0启用
     */
    @ApiModelProperty(value="标识 0停用、不等于0启用")
    private Long enable;

    /**
     * 需求填报id
     */
    @ApiModelProperty(value="需求填报id")
    private Long needsRequestId;

}
