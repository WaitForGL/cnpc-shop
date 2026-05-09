package com.cnpc.shop.standardcommodity.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * 中石油标准商品库
 *
 * @author yangmingquan
 * @date 2024-12-03 14:30:10
 */
@Getter
@Setter
@ToString
@ColumnWidth(30)
public class CnpcProductPriceExcelVO {

    /**
     * A码商品sku(物料编码)
     */
    @ExcelProperty(value = "mdg物料编码")
    private String mdgSku;

    /**
     * A码是否冻结：0.否，1.是
     */
    @ExcelProperty(value="A码是否冻结：0.否，1.是")
    private String alphaWhetherFreeze;

    /**
     * 8位码商品sku(物料编码)
     */
    @ExcelProperty(value = "mdm物料编码")
    private String mdmSku;

    /**
     * mdg（A码）分类编码
     */
    @ExcelProperty(value="mdg分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ExcelProperty(value="mdg分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ExcelProperty(value="mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ExcelProperty(value="mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdm（8位码）分类编码
     */
    @ExcelProperty(value="mdm分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ExcelProperty(value="mdm分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @ExcelProperty(value="mdm基本计量单位")
    private String mdmUnitCode;

    /**
     * mdm（8位码）基本计量单位描述
     */
    @ExcelProperty(value="mdm基本计量单位描述")
    private String mdmUnit;

    /**
     * 商品属性：商品名称
     */
    @ExcelProperty(value="商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：其他要求
     */
    @ExcelProperty(value="商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：短描述
     */
    @ExcelProperty(value="商品属性：短描述")
    private String prodInfoDescription;

    /**
     * 调价前价格
     */
    @ExcelProperty(value = "调价前价格（元）")
    private BigDecimal beforeChangePrice;

    /**
     * 调价前价格
     */
    @ExcelProperty(value = "调价日期")
    private String priceAdjustmentDateStr;

    /**
     * 调价后价格
     */
    @ExcelProperty(value = "调价后价格（元）")
    private BigDecimal changedPrice;
}
