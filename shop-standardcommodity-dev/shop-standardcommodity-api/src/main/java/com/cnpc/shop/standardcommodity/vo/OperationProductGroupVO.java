package com.cnpc.shop.standardcommodity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

/**
 * @author Created by liu2Yuan
 * @description  运营机构业务分页列表VO
 * @date Created in 2024/12/28 10:47
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class OperationProductGroupVO {

    /**
     * 提报人次
     */
    @ApiModelProperty(value = "提报人次")
    private Integer submitCount;

    /**
     * 最初提报时间
     */
    @ApiModelProperty(value = "最初提报时间")
    private LocalDateTime originSubmitTime;

    /**
     * 需求提报数量
     */
    @ApiModelProperty(value="需求提报数量")
    private Integer requestNumber;

    /**
     * 需求提报单位
     */
    @ApiModelProperty(value="需求提报二级单位")
    private String enterpriseSubmitDeptName;

    /**
     * 初次提交时间
     */
    @ApiModelProperty(value="初次提交时间")
    private LocalDateTime initialSubmissionTime;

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
    @ApiModelProperty(value = "商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ApiModelProperty(value = "商品属性：重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ApiModelProperty(value = "商品属性：功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ApiModelProperty(value = "商品属性：电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ApiModelProperty(value = "商品属性：容量")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：基准价
     */
    @ApiModelProperty(value = "商品属性：基准价")
    private String basePrice;

    /**
     * 提报ids
     */
    @ApiModelProperty(value = "提报ids")
    private String requestIds;
}
