package com.cnpc.shop.standardcommodity.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExportAdjustNeedsRequestVO {

    /**
     * 标准商品库ID
     */
    @ApiModelProperty(value = "标准商品库ID")
    @Excel(name = "标准商品流水号")
    private String mdmEsId;

    @ApiModelProperty(value = "调价批次号")
    @Excel(name = "调价批次号")
    private String adjustBatchCode;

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
    @ApiModelProperty(value="基准价格")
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
     * A码值
     */
    @Excel(name = "A码值")
    @ApiModelProperty(value = "A码值")
    private String alphaCode;

    /**
     * 26码
     */
    @Excel(name = "26码")
    @ApiModelProperty(value = "26码")
    private String mdmCode;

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
     * 上一级上下架状态
     */
    @Excel(name = "上一级上下架状态")
    @ApiModelProperty(value="上一级上下架状态")
    private String operationShelfState;

    /**
     * 下架原因
     */
    @Excel(name = "上一级下架原因")
    @ApiModelProperty(value="上一级下架原因")
    private String removeRemark;

    /**
     * 下架备注
     */
    @Excel(name = "上一级下架备注")
    @ApiModelProperty(value="上一级下架备注")
    private String delistingRemark;

    /**
     * 评审批次名称
     */
    @ApiModelProperty(value = "评审批次名称")
    @Excel(name = "评审批次名称")
    private String evaluationBatchName;

    /**
     * 评审批次号
     */
    @ApiModelProperty(value = "评审批次号")
    @Excel(name = "评审批次号")
    private String evaluationBatchCode;

    /**
     * 评审状态：上架/下架
     */
    @ApiModelProperty(value = "评审状态：上架/下架")
    @Excel(name = "评审状态：上架/下架")
    private String evaluationState;

    /**
     * 评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @Excel(name = "调价评审下架原因")
    @ApiModelProperty(value="评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String evaluationDelistingRemark;

    /**
     * 评审意见
     */
    @ApiModelProperty(value = "评审意见")
    @Excel(name = "评审意见")
    private String evaluationRemark;

    /**
     * 调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ColumnWidth(100)
    @ApiModelProperty(value="调价评审下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    @Excel(name = "下架原因补充描述： 价格存在问题，商品出现异议，商品链接失效且未找到其他有效链接，商品已停产无法销售，其他")
    private String evaluationDelistingRemarkDescription;
}
