package com.cnpc.shop.standardcommodity.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * @title: ReportDataDTO
 * @Author: wangyangyang
 * @Data: 2025/8/19 15:49
 * @Version 1.0
 */
@Getter
@Setter
@ToString
public class ReportDataDTO {


    /**
     * 行号
     */
    private Integer rowNum;

    /**
     * 失败原因
     */
    private String errorMsg;

    /**
     * 提报单号
     */
    @ApiModelProperty(value = "提报单号")
    @Excel(name = "提报单号",fixedIndex = 0)
    @NotBlank(message = "不能为空")
    private String purchaseRecordCode;


    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    @Excel(name = "物资分类")

    private String prodInfoGoodsType;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value = "商品属性：分类编码")
    @Excel(name = "分类编码")

    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value = "商品属性：分类名称")
    @Excel(name = "分类名称")

    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value = "商品属性：条形码")
    @Excel(name = "条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    @Excel(name = "商品名称")

    private String prodInfoName;

    /**
     * 商品属性：品牌
     */
    @ApiModelProperty(value = "商品属性：品牌")
    @Excel(name = "品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "商品属性：型号")
    @Excel(name = "型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "商品属性：产品规格")
    @Excel(name = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "商品属性：计量单位")
    @Excel(name = "计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value = "商品属性：包装规格")
    @Excel(name = "包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value = "商品属性：颜色")
    @Excel(name = "颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ApiModelProperty(value = "商品属性：重量")
    @Excel(name = "重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    @Excel(name = "材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ApiModelProperty(value = "商品属性：功率")
    @Excel(name = "功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ApiModelProperty(value = "商品属性：电压")
    @Excel(name = "电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ApiModelProperty(value = "商品属性：容量")
    @Excel(name = "容量")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    @Excel(name = "其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 短描述(申码用)
     */
    @ExcelProperty(value = "短描述")
    @Excel(name = "短描述")
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @ApiModelProperty(value = "基准价格")
    @Excel(name = "商品基准价")
    private BigDecimal basePrice;

    /**
     * 价格
     */
    @Excel(name = "商品价格")
    private String referenceGoodsPrice;

    /**
     * 参考商品链接
     */
    @Excel(name = "商品链接")
    private String referenceGoodsLink;

    /**
     * 备注
     */
    @Excel(name = "备注")
    private String operationRemark;

    /**
     * MDM信息
     */
    @ApiModelProperty(value = "MDM信息")
    @Excel(name = "MDM信息")
    private String mdmInfo;

    /**
     * MDG信息
     */
    @ApiModelProperty(value = "MDG信息")
    @Excel(name = "MDG信息")
    private String mdgInfo;


    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态")
    @Excel(name = "审核状态")
    private String submitState;

    /**
     * 运营人员审核备注
     */
    @ApiModelProperty(value = "运营人员审核备注")
    @Excel(name = "审核意见")
    private String operationAuditRemark;

    /**
     * A码值
     */
    @Excel(name = "A码值")
    @ApiModelProperty(value = "A码值")
    private String alphaCode;

    /**
     * A码是否冻结：0.否，1.是
     */
    @Excel(name = "A码是否冻结")
    @ApiModelProperty(value = "A码是否冻结：0.否，1.是")
    private String alphaWhetherFreeze;

    /**
     * 26码
     */
    @Excel(name = "26码")
    @ApiModelProperty(value = "26码")
    private String mdmCode;

    /**
     * cnpc商品编码
     */
    @Excel(name = "cnpc商品编码")
    @ApiModelProperty(value = "cnpc商品编码")
    private String cnpcProductCode;

    /**
     * 26码
     */
    @Excel(name = "暂不上架标记：正常、暂不上架")
    @ApiModelProperty(value = "暂不上架标记：正常、暂不上架")
    private String temporarilyNotShelf;
}
