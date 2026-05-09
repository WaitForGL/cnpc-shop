package com.cnpc.shop.standardcommodity.dto.operationpre;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * @author Created by liu2Yuan
 * @description mdm商品库excel导出VO
 * @date Created in 2024/12/26 15:31
 * @modified by ***
 */
@Getter
@ToString
@Setter
@ExcelIgnoreUnannotated
public class ImportOperationPreAudit implements IExcelDataModel, IExcelModel {
    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 商品属性：物资分类
     */
    @Excel(name = "物资分类")
    @ExcelProperty(value = "物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：分类编码
     */
    @Excel(name = "分类编码")
    @ExcelProperty(value = "分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @Excel(name = "分类名称")
    @ExcelProperty(value = "分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ExcelProperty(value = "商品名称")
    private String prodInfoName;

    /**
     * 品牌
     */
    @Excel(name = "品牌")
    @ExcelProperty(value = "品牌")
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
     * 价格
     */
    @Excel(name = "商品价格")
    @ExcelProperty(value = "商品价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 参考链接
     */
    @Excel(name = "商品链接")
    @ExcelProperty(value = "商品链接")
    private String referenceGoodsLink;

    /**
     * 提报单号
     */
    @Excel(name = "提报单号")
    @ExcelProperty(value = "提报单号")
    private String purchaseRecord;

    /**
     * 品类审核结果
     */
    @Excel(name = "品类审核结果")
    @ExcelProperty(value = "品类审核结果")
    private String undertakerPreAuditResult;

    /**
     * 品类审核意见
     */
    @ExcelProperty(value = "品类审核意见")
    @Excel(name = "品类审核意见")
    private String undertakerPreAuditRemark;
}
