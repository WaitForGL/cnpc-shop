package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  拒绝商品查询条件
 * @date Created in 2024/12/15 13:12
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class RejectedProductQuery {

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value="无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 第三方商品品牌
     */
    @ApiModelProperty(value="第三方商品品牌")
    private String thirdPartyProductBrand;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value="第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * mdg（A码）分类编码集合
     */
    @ApiModelProperty(value = "mdg（A码）分类编码集合")
    private String mdgCodes;

    /**
     * mdm编码集合
     */
    @ApiModelProperty(value = "mdm编码集合")
    private String mdmCodes;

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
     * 物资分类名称
     */
    @ApiModelProperty(value = "物资分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value="商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 分类编码
     */
    @ApiModelProperty(value = "分类编码")
    private String mdmCatCode;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    private String mdmCatName;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @ApiModelProperty(value = "所属品牌")
    private String prodInfoBrand;

    /**
     * 型号
     */
    @ApiModelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @ApiModelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @ApiModelProperty(value = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @ApiModelProperty(value = "颜色")
    private String prodInfoColor;

    /**
     * 重量（g）
     */
    @ApiModelProperty(value = "重量（g）")
    private String prodInfoWeight;

    /**
     * 材质
     */
    @ApiModelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 功率（W）
     */
    @ApiModelProperty(value = "功率（W）")
    private String prodInfoPower;

    /**
     * 电压（V）
     */
    @ApiModelProperty(value = "电压（V）")
    private String prodInfoVoltage;

    /**
     * 容量（L）
     */
    @ApiModelProperty(value = "容量（L）")
    private String prodInfoCapacity;

    /**
     * 其它要求
     */
    @ApiModelProperty(value = "其它要求")
    private String prodInfoOtherRequirements;

    /**
     * 短描述(申码用)
     */
    @ApiModelProperty(value = "短描述(申码用)")
    private String prodInfoDescription;

    /**
     * 批次
     */
    @ApiModelProperty(value = "批次")
    private String batchCode;

    /**
     * 拒绝原因
     */
    @ApiModelProperty(value="拒绝原因")
    private String refusalCause;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="是否下一页: 当前页 0 下一页 1")
    private String nxtPage;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引")
    private List<Object> nextSearchAfter;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="当前页数量")
    private int size;

    /**
     * 导出id列表
     */
    @ApiModelProperty(value = "导出id列表")
    private List<String> ids;

}
