package com.cnpc.shop.standardcommodity.vo.adjust;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
public class ExportNeedsExcelVO {

    @ApiModelProperty(value = "提报单号")
    @Excel(name = "提报单号")
    private String purchaseRecord;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    @Excel(name = "物资分类")
    private String prodInfoGoodsType;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "MDG分类编码")
    @Excel(name = "MDG分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "MDG分类名称")
    @Excel(name = "MDG分类名称")
    private String mdgCatName;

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
     * 是否具备市场通用性【0否 1是】
     */
    @Excel(name = "是否具备市场通用性")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @Excel(name = "是否存在以品牌指定等方式违反招标六项禁令")
    private String whetherViolateTenderBan;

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
     * 评审状态：上架/下架
     */
    @ApiModelProperty(value = "评审状态：上架/下架")
    @Excel(name = "评审状态：上架/下架")
    private String evaluationState;

    /**
     * 评审意见
     */
    @ApiModelProperty(value = "评审意见")
    @Excel(name = "评审意见")
    private String evaluationRemark;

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
     * 暂不上架标记
     */
    @Excel(name = "暂不上架标记：正常、暂不上架")
    @ApiModelProperty(value = "暂不上架标记：正常、暂不上架")
    private String temporarilyNotShelf;

    public void setWhetherMarketGenerality(String whetherMarketGenerality) {
        if ("0".equals(whetherMarketGenerality)) {
            this.whetherMarketGenerality = "否";
        } else if ("1".equals(whetherMarketGenerality)) {
            this.whetherMarketGenerality = "是";
        } else {
            this.whetherMarketGenerality = whetherMarketGenerality;
        }
    }

    public void setWhetherViolateTenderBan(String whetherViolateTenderBan) {
        if ("0".equals(whetherViolateTenderBan)) {
            this.whetherViolateTenderBan = "否";
        } else if ("1".equals(whetherViolateTenderBan)) {
            this.whetherViolateTenderBan = "是";
        } else {
            this.whetherViolateTenderBan = whetherViolateTenderBan;
        }
    }
}
