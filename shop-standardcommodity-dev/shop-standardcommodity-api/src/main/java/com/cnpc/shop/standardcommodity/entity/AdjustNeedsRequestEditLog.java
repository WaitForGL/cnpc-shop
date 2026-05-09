package com.cnpc.shop.standardcommodity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 调价-需求填报员-需求填报表
 *
 * @author yangmingquan
 * @date 2025-08-12 11:08:04
 */
@Data
@TableName("tb_adjust_needs_request_edit_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "调价-需求填报员-需求填报表")
public class AdjustNeedsRequestEditLog extends Model<AdjustNeedsRequestEditLog> {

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
     * 需求填报id
     */
    @ApiModelProperty(value="需求填报id")
    private Long needsRequestId;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value="mdg（A码）主表ID")
    private Long mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value="mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @ApiModelProperty(value="mdg（A码）产品特性 json")
    private String mdgCategoryAttributiveJson;

    /**
     * mdm（8位码）主表id
     */
    @ApiModelProperty(value="mdm（8位码）主表id")
    private Long mdmId;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value="mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value="mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @ApiModelProperty(value="mdm（8位码）基本计量单位")
    private String mdmUnitCode;

    /**
     * mdm（8位码）基本计量单位描述
     */
    @ApiModelProperty(value="mdm（8位码）基本计量单位描述")
    private String mdmUnit;

    /**
     * mdm（8位码）产品特性 json
     */
    @ApiModelProperty(value="mdm（8位码）产品特性 json")
    private String mdmCategoryAttributiveJson;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value="提报类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @ApiModelProperty(value="无商品填报：参考商品链接")
    private String referenceGoodsLink;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value="无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @ApiModelProperty(value="价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value="商品属性：物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value="商品属性：分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value="商品属性：分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value="商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value="商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：所属品牌
     */
    @ApiModelProperty(value="商品属性：所属品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value="商品属性：型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value="商品属性：产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value="商品属性：计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value="商品属性：包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value="商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量（g）
     */
    @ApiModelProperty(value="商品属性：重量（g）")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value="商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率（W）
     */
    @ApiModelProperty(value="商品属性：功率（W）")
    private String prodInfoPower;

    /**
     * 商品属性：电压（V）
     */
    @ApiModelProperty(value="商品属性：电压（V）")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量（L）
     */
    @ApiModelProperty(value="商品属性：容量（L）")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value="商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：短描述
     */
    @ApiModelProperty(value="商品属性：短描述")
    private String prodInfoDescription;

    /**
     * 变更类型:0.需求申请人 1.企业电商管理员，2.运营专员 3.组长单位 
     */
    @ApiModelProperty(value="变更类型:0.需求申请人 1.企业电商管理员，2.运营专员 3.组长单位 ")
    private String editType;

    /**
     * 变更人
     */
    @ApiModelProperty(value="变更人")
    private String editUserFullName;

    /**
     * 变更日期
     */
    @ApiModelProperty(value="变更日期")
    private LocalDateTime editDate;

}
