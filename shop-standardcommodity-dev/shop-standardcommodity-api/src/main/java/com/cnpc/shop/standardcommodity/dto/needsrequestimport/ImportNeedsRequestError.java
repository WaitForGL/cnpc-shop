package com.cnpc.shop.standardcommodity.dto.needsrequestimport;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;

/**
 * @author Created by liu2Yuan
 * @description  mdm商品库excel导出VO
 * @date Created in 2024/12/26 15:31
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class ImportNeedsRequestError implements IExcelDataModel, IExcelModel {

    /**
     * 行号
     */
    @Excel(name="序号")
    private Integer rowNum;

    /**
     * 错误信息
     */
    @Excel(name="错误信息")
    private String errorMsg;

    /**
     * 商品属性：物资分类
     */
    @Excel(name = "物资分类")
    @ExcelProperty(value = "物资分类")
    private String prodInfoGoodsType;

    /**
     * mdg（A码）分类编码
     */
    @Excel(name = "MDG分类编码")
    @ExcelProperty(value = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @Excel(name = "MDG分类名称")
    @ExcelProperty(value = "MDG分类名称")
    private String mdgCatName;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ExcelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @Excel(name = "所属品牌")
    @ExcelProperty(value = "所属品牌")
    private String prodInfoBrand;

    /**
     * 型号
     */
    @Excel(name = "型号")
    @ExcelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @Excel(name = "产品规格")
    @ExcelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @Excel(name = "计量单位")
    @ExcelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @Excel(name = "包装规格")
    @ExcelProperty(value = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @Excel(name = "颜色")
    @ExcelProperty(value = "颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量（g）
     */
    @Excel(name = "重量")
    @ExcelProperty(value = "重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @Excel(name = "材质")
    @ExcelProperty(value = "材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率（W）
     */
    @Excel(name = "功率")
    @ExcelProperty(value = "功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压（V）
     */
    @Excel(name = "电压")
    @ExcelProperty(value = "电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量（L）
     */
    @Excel(name = "容量")
    @ExcelProperty(value = "容量")
    private String prodInfoCapacity;

    /**
     * 其他要求
     */
    @Excel(name = "其他要求")
    @ExcelProperty(value = "其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 是否具备市场通用性【0否 1是】
     */
    @Excel(name = "是否具备市场通用性")
    @ExcelProperty(value = "是否具备市场通用性")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @Excel(name = "是否存在以品牌指定等方式违反招标六项禁令")
    @ExcelProperty(value = "是否存在以品牌指定等方式违反招标六项禁令")
    private String whetherViolateTenderBan;

    /**
     * 商品来源
     */
    @Excel(name = "商品来源")
    @ExcelProperty(value = "商品来源")
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @Excel(name = "链接价格")
    @ExcelProperty(value = "链接价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 参考链接
     */
    @Excel(name = "社会主流电商链接")
    @ExcelProperty(value = "社会主流电商链接")
    private String referenceGoodsLink;
}
