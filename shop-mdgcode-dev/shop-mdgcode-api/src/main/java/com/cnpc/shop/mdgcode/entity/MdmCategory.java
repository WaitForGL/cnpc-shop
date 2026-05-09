package com.cnpc.shop.mdgcode.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 品类表
 *
 * @author yangmingquan
 * @date 2024-11-13 16:07:07
 */
@Data
@TableName("tb_mdm_category")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "mdm-品类表")
public class MdmCategory extends Model<MdmCategory> {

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
     * 分类编码
     */
    @ApiModelProperty(value="分类编码")
    private String catCode;

    /**
     * 父分类编码
     */
    @ApiModelProperty(value="父分类编码")
    private String parentCode;

    /**
     * 分类名称
     */
    @ApiModelProperty(value="分类名称")
    private String catName;

    /**
     * 分类层级数
     */
    @ApiModelProperty(value="分类层级数")
    private Integer catLevel;

    /**
     * 状态(1:有效，0:无效)
     */
    @ApiModelProperty(value="状态(1:有效，0:无效)")
    private String state;

    /**
     * 品类属性拼接规则(一般之应用与最下级品类)
     */
    @ApiModelProperty(value="品类属性拼接规则(一般之应用与最下级品类)")
    private String categoryAttributeRules;

    /**
     * 品类属性拼接规则(一般之应用与最下级品类)-描述
     */
    @TableField(exist = false)
    @ApiModelProperty(value="品类属性拼接规则(一般之应用与最下级品类)-描述")
    private String categoryAttributeRuleNames;

    /**
     * 品类属性拼接规则(一般之应用与最下级品类)-编码
     */
    @TableField(exist = false)
    @ApiModelProperty(value="品类属性拼接规则(一般之应用与最下级品类)-编码")
    private String categoryAttributeRuleCodes;

    /**
     * 品类属性拼接规则(一般之应用与最下级品类)-列表
     */
    @TableField(exist = false)
    @ApiModelProperty(value="品类属性拼接规则(一般之应用与最下级品类)-列表")
    private List<Object> categoryAttributeRuleList;

    /**
     * 属性列表
     */
    @TableField(exist = false)
    @ApiModelProperty(value="属性列表")
    private List<MdmAttributive> attributiveList;

    /**
     * 单位 1吨 2件 3千克
     */
    @ApiModelProperty(value="单位 1吨 2件 3千克")
    private String unit;

    /**
     * 基本计量单位代码
     */
    @ApiModelProperty(value="基本计量单位代码")
    private String unitCode;

    /**
     * 标包code
     */
    @ApiModelProperty(value = "标包")
    private String standardPackage;

    /**
     * 物资分类
     */
    @ApiModelProperty(value = "物资分类")
    private String materialClassification;

    /**
     * 物资分类编码
     */
    @ApiModelProperty(value = "物资分类编码")
    private String materialClassificationCode;

    /**
     * 计量单位表id
     */
    @ApiModelProperty(value = "计量单位表id")
    private Long unitId;

    /**
     * icon
     */
    @ApiModelProperty(value = "图标")
    private String icon;

}
