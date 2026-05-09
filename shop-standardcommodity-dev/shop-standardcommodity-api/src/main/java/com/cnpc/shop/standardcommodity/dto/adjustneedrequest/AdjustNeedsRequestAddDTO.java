package com.cnpc.shop.standardcommodity.dto.adjustneedrequest;

import com.cnpc.shop.standardcommodity.anno.FillEmptyField;
import com.cnpc.shop.standardcommodity.dto.needsrequest.NeedsRequestThirdProductAddDTO;
import com.cnpc.shop.standardcommodity.entity.AdjustAuditReferencePrice;
import com.cnpc.shop.standardcommodity.util.MyStringUtils;
import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 需求填报员-采购申请表
 *
 * @author yangmingquan
 * @date 2024-12-09 18:35:52
 */
@ApiModel(value = "调价-需求填报员-采购申请表1")
@Getter
@Setter
@ToString
public class AdjustNeedsRequestAddDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @ApiModelProperty(value = "id")
    private Long id;

    /**
     * 第三方商品表id
     */
    @ApiModelProperty(value = "第三方商品表id")
    private String thirdPartyProductId;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value = "第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value = "mdg（A码）主表ID")
    private Long mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value = "mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value = "mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @ApiModelProperty(value = "mdg（A码）产品特性 json")
    private String mdgCategoryAttributiveJson;

    /**
     * mdg短描述
     */
    @ApiModelProperty(value = "mdg短描述")
    private String mdgShortDescription;

    /**
     * mdm（8位码）主表id
     */
    @ApiModelProperty(value = "mdm（8位码）主表id")
    private Long mdmId;

    /**
     * mdm（8位码）分类编码
     */
    @ApiModelProperty(value = "mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @ApiModelProperty(value = "mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @ApiModelProperty(value = "mdm（8位码）基本计量单位")
    private String mdmUnitCode;

    /**
     * mdm（8位码）基本计量单位描述
     */
    @ApiModelProperty(value = "mdm（8位码）基本计量单位描述")
    private String mdmUnit;

    /**
     * mdm（8位码）产品特性 json
     */
    @ApiModelProperty(value = "mdm（8位码）产品特性 json")
    private String mdmCategoryAttributiveJson;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value = "提报类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @ApiModelProperty(value = "无商品填报：参考商品链接")
    private String referenceGoodsLink;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value = "无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private BigDecimal referenceGoodsPrice;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String auditRemark;

    /**
     * 提报的第三方商品
     */
    @ApiModelProperty(value = "提报的第三方商品")
    private NeedsRequestThirdProductAddDTO needsProduct;

    /**
     * 特征属性成员列表
     */
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    private List<AttributiveValueMember> mdgAttributiveValueMemberList;

    /**
     * A码值
     */
    @ApiModelProperty(value = "A码值")
    private String alphaCode;

    /**
     * 是否存在A码
     */
    @ApiModelProperty(value = "是否存在A码")
    private String alphaCodeHave;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    @NotBlank(message = "物资分类不能为空!")
    @FillEmptyField
    private String prodInfoGoodsType;

    /**
     * 商品属性：物资分类字典值
     */
    @ApiModelProperty(value = "商品属性：物资分类字典值")
    private String prodInfoGoodsTypeDict;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value = "商品属性：分类编码")
    @NotBlank(message = "分类编码不能为空!")
    @FillEmptyField
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value = "商品属性：分类名称")
    @NotBlank(message = "分类名称不能为空!")
    @FillEmptyField
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value = "商品属性：条形码")
    @FillEmptyField
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    @NotBlank(message = "商品名称不能为空!")
    @FillEmptyField
    private String prodInfoName;

    /**
     * 商品属性：品牌
     */
    @ApiModelProperty(value = "商品属性：品牌")
    @NotBlank(message = "品牌不能为空!")
    @FillEmptyField
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "商品属性：型号")
    @FillEmptyField
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "商品属性：产品规格")
    @FillEmptyField
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "商品属性：计量单位")
    @NotBlank(message = "计量单位不能为空!")
    @FillEmptyField
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value = "商品属性：包装规格")
    @FillEmptyField
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value = "商品属性：颜色")
    @FillEmptyField
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ApiModelProperty(value = "商品属性：重量")
    @FillEmptyField
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    @FillEmptyField
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ApiModelProperty(value = "商品属性：功率")
    @FillEmptyField
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ApiModelProperty(value = "商品属性：电压")
    @FillEmptyField
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ApiModelProperty(value = "商品属性：容量")
    @FillEmptyField
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    @FillEmptyField
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：短描述
     */
    @ApiModelProperty(value = "商品属性：短描述")
    @FillEmptyField
    private String prodInfoDescription;

    /**
     * 运营人员备注
     */
    @ApiModelProperty(value = "运营人员备注")
    private String operationRemark;

    /**
     * 定价模型基准价格
     */
    @ApiModelProperty(value="定价模型基准价格")
    private BigDecimal modelBasePrice;

    /**
     * 基准价格
     */
    @ApiModelProperty(value="基准价格")
    private BigDecimal basePrice;

    /**
     * 调整标识： 0、无需调整 1、26码待补充
     */
    @ApiModelProperty(value = "调整标识： 0、无需调整 1、26码待补充")
    private String mdmAdjustFlag;

    /**
     * 调整标识： 0、无需调整 1、a码待补充
     */
    @ApiModelProperty(value = "调整标识： 0、无需调整 1、a码待补充")
    private String alphaAdjustFlag;

    /**
     * 运营设置 0下架 1上架
     */
    @ApiModelProperty(value="运营设置 0下架 1上架")
    private String operationShelfState;

    /**
     * 下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他
     */
    @ApiModelProperty(value = "下架原因 0价格存在问题，1商品出现异议，2商品链接失效且未找到其他有效链接，3商品已停产无法销售，4其他")
    private String delistingRemark;

    /**
     * 下架备注
     */
    @ApiModelProperty(value="下架备注")
    private String removeRemark;

    /**
     * 参考定价链接(基准价)
     */
    @ApiModelProperty(value="参考定价链接(基准价)")
    private List<AdjustAuditReferencePrice> auditReferencePrices;

    /**
     * 采购清单第一次进入（0否1是）
     */
    @ApiModelProperty(value = "采购清单第一次进入（0否 1是）")
    private String procurementListFirstIn;

    public void setId(Long id) {
        this.id = id;
    }

    public void setThirdPartyProductId(String thirdPartyProductId) {
        this.thirdPartyProductId = thirdPartyProductId;
    }

    public void setThirdPartyProductSource(String thirdPartyProductSource) {
        this.thirdPartyProductSource = thirdPartyProductSource;
    }

    public void setMdgCategoryId(Long mdgCategoryId) {
        this.mdgCategoryId = mdgCategoryId;
    }

    public void setMdgCatCode(String mdgCatCode) {
        this.mdgCatCode = mdgCatCode;
    }

    public void setMdgCatName(String mdgCatName) {
        this.mdgCatName = mdgCatName;
    }

    public void setMdgUnitCode(String mdgUnitCode) {
        this.mdgUnitCode = mdgUnitCode;
    }

    public void setMdgUnit(String mdgUnit) {
        this.mdgUnit = mdgUnit;
    }

    public void setMdgCategoryAttributiveJson(String mdgCategoryAttributiveJson) {
        this.mdgCategoryAttributiveJson = mdgCategoryAttributiveJson;
    }

    public void setMdmId(Long mdmId) {
        this.mdmId = mdmId;
    }

    public void setMdmCatCode(String mdmCatCode) {
        this.mdmCatCode = mdmCatCode;
    }

    public void setMdmCatName(String mdmCatName) {
        this.mdmCatName = mdmCatName;
    }

    public void setMdmUnitCode(String mdmUnitCode) {
        this.mdmUnitCode = mdmUnitCode;
    }

    public void setMdmUnit(String mdmUnit) {
        this.mdmUnit = mdmUnit;
    }

    public void setMdmCategoryAttributiveJson(String mdmCategoryAttributiveJson) {
        this.mdmCategoryAttributiveJson = mdmCategoryAttributiveJson;
    }

    public void setSubmissionType(String submissionType) {
        this.submissionType = submissionType;
    }

    public void setReferenceGoodsLink(String referenceGoodsLink) {
        if (null != referenceGoodsLink) {
            this.referenceGoodsLink = MyStringUtils.characterEscapeReplace(referenceGoodsLink.trim());
        }
    }

    public void setReferenceGoodsPlatform(String referenceGoodsPlatform) {
        if (null != referenceGoodsPlatform) {
            this.referenceGoodsPlatform = MyStringUtils.characterEscapeReplace(referenceGoodsPlatform.trim());
        }
    }

    public void setReferenceGoodsPrice(BigDecimal referenceGoodsPrice) {
        this.referenceGoodsPrice = referenceGoodsPrice;
    }

    public void setAuditRemark(String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setNeedsProduct(NeedsRequestThirdProductAddDTO needsProduct) {
        this.needsProduct = needsProduct;
    }

    public void setMdgAttributiveValueMemberList(List<AttributiveValueMember> mdgAttributiveValueMemberList) {
        this.mdgAttributiveValueMemberList = mdgAttributiveValueMemberList;
    }

    public void setProdInfoGoodsType(String prodInfoGoodsType) {
        if (null != prodInfoGoodsType) {
            this.prodInfoGoodsType = MyStringUtils.characterEscapeReplace(prodInfoGoodsType.trim());
        }
    }

    public void setProdInfoGoodsTypeDict(String prodInfoGoodsTypeDict) {
        this.prodInfoGoodsTypeDict = prodInfoGoodsTypeDict;
    }

    public void setProdInfoGoodsTypeCode(String prodInfoGoodsTypeCode) {
        if (null != prodInfoGoodsTypeCode) {
            this.prodInfoGoodsTypeCode = MyStringUtils.characterEscapeReplace(prodInfoGoodsTypeCode.trim());
        }
    }

    public void setProdInfoGoodsTypeName(String prodInfoGoodsTypeName) {
        if (null != prodInfoGoodsTypeName) {
            this.prodInfoGoodsTypeName = MyStringUtils.characterEscapeReplace(prodInfoGoodsTypeName.trim());
        }
    }

    public void setProdInfoBarCode(String prodInfoBarCode) {
        if (null != prodInfoBarCode) {
            this.prodInfoBarCode = MyStringUtils.characterEscapeReplace(prodInfoBarCode.trim());
        }
    }

    public void setProdInfoName(String prodInfoName) {
        if (null != prodInfoName) {
            this.prodInfoName = MyStringUtils.characterEscapeReplace(prodInfoName.trim());
        }
    }

    public void setProdInfoBrand(String prodInfoBrand) {
        if (null != prodInfoBrand) {
            this.prodInfoBrand = MyStringUtils.characterEscapeReplace(prodInfoBrand.trim());
        }
    }

    public void setProdInfoModel(String prodInfoModel) {
        if (null != prodInfoModel) {
            this.prodInfoModel = MyStringUtils.characterEscapeReplace(prodInfoModel.trim());
        }
    }

    public void setProdInfoSpecifications(String prodInfoSpecifications) {
        if (null != prodInfoSpecifications) {
            this.prodInfoSpecifications = MyStringUtils.characterEscapeReplace(prodInfoSpecifications.trim());
        }
    }

    public void setProdInfoUnit(String prodInfoUnit) {
        if (null != prodInfoUnit) {
            this.prodInfoUnit = MyStringUtils.characterEscapeReplace(prodInfoUnit.trim());
        }
    }

    public void setProdInfoPackingSize(String prodInfoPackingSize) {
        if (null != prodInfoPackingSize) {
            this.prodInfoPackingSize = MyStringUtils.characterEscapeReplace(prodInfoPackingSize.trim());
        }
    }

    public void setProdInfoColor(String prodInfoColor) {
        if (null != prodInfoColor) {
            this.prodInfoColor = MyStringUtils.characterEscapeReplace(prodInfoColor.trim());
        }
    }

    public void setProdInfoWeight(String prodInfoWeight) {
        if (null != prodInfoWeight) {
            this.prodInfoWeight = MyStringUtils.characterEscapeReplace(prodInfoWeight.trim());
        }
    }

    public void setProdInfoMaterial(String prodInfoMaterial) {
        if (null != prodInfoMaterial) {
            this.prodInfoMaterial = MyStringUtils.characterEscapeReplace(prodInfoMaterial.trim());
        }
    }

    public void setProdInfoPower(String prodInfoPower) {
        if (null != prodInfoPower) {
            this.prodInfoPower = MyStringUtils.characterEscapeReplace(prodInfoPower.trim());
        }
    }

    public void setProdInfoVoltage(String prodInfoVoltage) {
        if (null != prodInfoVoltage) {
            this.prodInfoVoltage = MyStringUtils.characterEscapeReplace(prodInfoVoltage.trim());
        }
    }

    public void setProdInfoCapacity(String prodInfoCapacity) {
        if (null != prodInfoCapacity) {
            this.prodInfoCapacity = MyStringUtils.characterEscapeReplace(prodInfoCapacity.trim());
        }
    }

    public void setProdInfoOtherRequirements(String prodInfoOtherRequirements) {
        if (null != prodInfoOtherRequirements) {
            this.prodInfoOtherRequirements = MyStringUtils.characterEscapeReplace(prodInfoOtherRequirements.trim());
        }
    }

    public void setProdInfoDescription(String prodInfoDescription) {
        if (null != prodInfoDescription) {
            this.prodInfoDescription = MyStringUtils.characterEscapeReplace(prodInfoDescription.trim());
        }
    }

    public void setMdgShortDescription(String mdgShortDescription) {
        if (null != mdgShortDescription) {
            this.mdgShortDescription = MyStringUtils.characterEscapeReplace(mdgShortDescription.trim());
        }
    }

    public void setAlphaCode(String alphaCode) {
        this.alphaCode = alphaCode;
    }

    public void setAlphaCodeHave(String alphaCodeHave) {
        this.alphaCodeHave = alphaCodeHave;
    }

    public void setOperationRemark(String operationRemark) {
        this.operationRemark = operationRemark;
    }

    public void setProcurementListFirstIn(String procurementListFirstIn) {
        this.procurementListFirstIn = procurementListFirstIn;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }
}
