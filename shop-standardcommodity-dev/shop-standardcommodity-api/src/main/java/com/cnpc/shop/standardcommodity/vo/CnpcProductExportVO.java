package com.cnpc.shop.standardcommodity.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * @program: shop
 * @description: 标准商品库
 * @author: xueyh
 * @create: 2024-12-17 10:21
 **/
@Getter
@Setter
@ToString
public class CnpcProductExportVO {
    /**
     * 序号
     */
    @Excel(name = "序号")
    private Integer rowNumber;

    /**
     * mdg（A码）分类编码
     */
    @Excel(name="MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @Excel(name="MDG分类名称")
    private String mdgCatName;


    /**
     * mdm（8位码）分类编码
     */
    @Excel(name="MDM分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @Excel(name="MDM分类名称")
    private String mdmCatName;

    /**
     * 商品属性：商品名称
     */
    @Excel(name="商品名称")
    private String prodInfoName;

    /**
     * mdm（8位码）产品特性 json
     */
    @Excel(name = "规格型号")
    private List<AttributiveValueMember> mdmCategoryAttributiveJson;


    /**
     * 商品属性：短描述
     */
    @Excel(name="短描述")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @Excel(name="基准价格")
    private BigDecimal standardPrice;

    /**
     * A码商品sku(物料编码)
     */
    @Excel(name = "MDG物料编码")
    private String mdgSku;

    /**
     * 8位码商品sku(物料编码)
     */
    @Excel(name="MDM物流编码")
    private String mdmSku;

}
