package com.cnpc.shop.standardcommodity.vo.needsrequestlog;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 需求填报员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-12-27 11:09:04
 */
@Data
@ApiModel(value = "需求填报员-采购申请表")
public class NeedsRequestEditLogCompareVO  {

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "MDG分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value = "MDG基本计量单位")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @ApiModelProperty(value = "mdg（A码）产品特性 json")
    private String mdgCategoryAttributiveJson;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value = "mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value = "mdm（8位码）分类名称")
    private String mdmCatName;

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
}
