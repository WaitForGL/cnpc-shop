package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.cnpc.shop.standardcommodity.anno.NotCompareField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 需求填报员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-12-27 11:09:04
 */
@Data
@TableName("tb_needs_request_edit_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "需求填报员-采购申请表")
public class NeedsRequestEditLog extends Model<NeedsRequestEditLog> {

    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    @NotCompareField
    private Long id;

    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建人")
    @NotCompareField
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty(value = "更新人")
    @NotCompareField
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "创建时间")
    @NotCompareField
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField(update = "now()", fill = FieldFill.INSERT_UPDATE)
    @NotCompareField
    private LocalDateTime updatedTime;

    /**
     * delFlag
     */
    @TableLogic
    @ApiModelProperty(value = "delFlag")
    @NotCompareField
    private Integer delFlag;

    /**
     * 部门id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "部门id")
    @NotCompareField
    private Integer deptId;

    /**
     * 租户id
     */
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "租户id", hidden = true)
    @NotCompareField
    private Integer tenantId;

    /**
     * 乐观锁
     */
    @ApiModelProperty(value = "乐观锁")
    @Version
    @NotCompareField
    private Integer revision;

    /**
     * 需求填报id
     */
    @ApiModelProperty(value = "需求填报id")
    @NotCompareField
    private Long needsRequestId;

    /**
     * mdg主表ID
     */
    @ApiModelProperty(value = "mdg主表ID")
    @NotCompareField
    private Long mdgCategoryId;

    /**
     * mdg分类编码
     */
    @ApiModelProperty(value = "mdg分类编码")
    @NotCompareField
    private String mdgCatCode;

    /**
     * mdg分类名称
     */
    @ApiModelProperty(value = "mdg分类名称")
    private String mdgCatName;

    /**
     * mdg基本计量单位代码
     */
    @ApiModelProperty(value = "mdg基本计量单位代码")
    @NotCompareField
    private String mdgUnitCode;

    /**
     * mdg基本计量单位描述
     */
    @ApiModelProperty(value = "mdg基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg产品特性
     */
    @ApiModelProperty(value = "mdg产品特性")
    private String mdgCategoryAttributiveJson;

    /**
     * mdm主表id
     */
    @ApiModelProperty(value = "mdm主表id")
    @NotCompareField
    private Long mdmId;

    /**
     * mdm分类编码
     */
    @ApiModelProperty(value = "mdm分类编码")
    @NotCompareField
    private String mdmCatCode;

    /**
     * mdm分类名称
     */
    @ApiModelProperty(value = "mdm分类名称")
    @NotCompareField
    private String mdmCatName;

    /**
     * mdm基本计量单位
     */
    @ApiModelProperty(value = "mdm基本计量单位")
    @NotCompareField
    private String mdmUnitCode;

    /**
     * mdm基本计量单位描述
     */
    @ApiModelProperty(value = "mdm基本计量单位描述")
    @NotCompareField
    private String mdmUnit;

    /**
     * mdm产品特性
     */
    @ApiModelProperty(value = "mdm产品特性")
    @NotCompareField
    private String mdmCategoryAttributiveJson;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value = "提报类型 1有商品填报 2第三方商品池无商品填报")
    @NotCompareField
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @ApiModelProperty(value = "无商品填报：参考商品链接")
    private String referenceGoodsLink;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value = "无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value = "商品属性：分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value = "商品属性：分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value = "商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：所属品牌
     */
    @ApiModelProperty(value = "商品属性：所属品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "商品属性：型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "商品属性：产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "商品属性：计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value = "商品属性：包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value = "商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量（g）
     */
    @ApiModelProperty(value = "商品属性：重量（g）")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率（W）
     */
    @ApiModelProperty(value = "商品属性：功率（W）")
    private String prodInfoPower;

    /**
     * 商品属性：电压（V）
     */
    @ApiModelProperty(value = "商品属性：电压（V）")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量（L）
     */
    @ApiModelProperty(value = "商品属性：容量（L）")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    private BigDecimal basePrice;

    /**
     * 商品属性：短描述
     */
    @ApiModelProperty(value = "商品属性：短描述")
    @NotCompareField
    private String prodInfoDescription;

    /**
     * 变更类型:1.企业电商管理员，2.运营专员 3.组长单位
     */
    @ApiModelProperty(value = "变更类型:1.企业电商管理员，2.运营专员 3.组长单位")
    @NotCompareField
    private String editType;

    /**
     * 变更人
     */
    @ApiModelProperty(value = "变更人")
    @NotCompareField
    private String editUserFullName;

    /**
     * 变更日期
     */
    @ApiModelProperty(value = "变更日期")
    @NotCompareField
    private LocalDateTime editDate;

}
