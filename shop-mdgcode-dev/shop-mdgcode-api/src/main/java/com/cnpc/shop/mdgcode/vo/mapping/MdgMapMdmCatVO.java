package com.cnpc.shop.mdgcode.vo.mapping;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by gongzhenhuan
 * @description  8位码分类列表vo
 * @date Created in 2024-12-24 08:32:23
 */
@Getter
@Setter
@ToString
public class MdgMapMdmCatVO {
    /**
     * mdg主表ID
     */
    @ApiModelProperty(value="mdg主表ID")
    private Long mdgCategoryId;

    /**
     * mdg分类编码
     */
    @ApiModelProperty(value="mdg分类编码")
    private String mdgCatCode;

    /**
     * mdg分类名称
     */
    @ApiModelProperty(value="mdg分类名称")
    private String mdgCatName;

    /**
     * mdg基本计量单位代码
     */
    @ApiModelProperty(value="mdg基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg基本计量单位描述
     */
    @ApiModelProperty(value="mdg基本计量单位描述")
    private String mdgUnit;

    /**
     * mdm分类编码
     */
    @ApiModelProperty(value="mdm分类编码")
    private String mdmCatCode;

    /**
     * mdm分类名称
     */
    @ApiModelProperty(value="mdm分类名称")
    private String mdmCatName;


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
}
