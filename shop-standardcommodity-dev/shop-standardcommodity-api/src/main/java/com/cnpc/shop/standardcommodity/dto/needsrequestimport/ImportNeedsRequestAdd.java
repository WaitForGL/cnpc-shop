package com.cnpc.shop.standardcommodity.dto.needsrequestimport;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.cnpc.shop.standardcommodity.anno.FillEmptyField;
import com.cnpc.shop.standardcommodity.util.ImportBaseEntity;
import com.cnpc.shop.standardcommodity.util.MyStringUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.math.BigDecimal;

/**
 * @author Created by liu2Yuan
 * @description mdm商品库excel导出VO
 * @date Created in 2024/12/26 15:31
 * @modified by ***
 */
@Getter
@ToString
@ExcelIgnoreUnannotated
public class ImportNeedsRequestAdd extends ImportBaseEntity {

    /**
     * 商品属性：物资分类
     */
    @ExcelProperty(value = "物资分类")
    @NotBlank(message = "物资分类不能为空")
    private String prodInfoGoodsType;

    /**
     * mdg（A码）分类编码
     */
    @ExcelProperty(value = "MDG分类编码")
    @NotBlank(message = "MDG分类编码不能为空")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ExcelProperty(value = "MDG分类名称")
    @NotBlank(message = "MDG分类名称不能为空")
    private String mdgCatName;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    @NotBlank(message = "商品名称不能为空")
    @Length(max = 128, message = "商品名称最大长度为128个字符")
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @ExcelProperty(value = "所属品牌")
    @Length(max = 128, message = "所属品牌最大长度为128个字符")
    @NotBlank(message = "所属品牌不能为空")
    @FillEmptyField
    private String prodInfoBrand;

    /**
     * 型号
     */
    @ExcelProperty(value = "型号")
    @Length(max = 100, message = "型号最大长度为100个字符")
    @FillEmptyField
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @ExcelProperty(value = "产品规格")
    @Length(max = 100, message = "产品规格最大长度为100个字符")
    @FillEmptyField
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @ExcelProperty(value = "计量单位")
    @NotBlank(message = "计量单位不能为空")
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @ExcelProperty(value = "包装规格")
    @Length(max = 100, message = "包装规格最大长度为100个字符")
    @FillEmptyField
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @ExcelProperty(value = "颜色")
    @Length(max = 40, message = "颜色最大长度为40个字符")
    @FillEmptyField
    private String prodInfoColor;

    /**
     * 商品属性：重量（g）
     */
    @ExcelProperty(value = "重量")
    @Length(max = 40, message = "重量最大长度为40个字符")
    @FillEmptyField
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ExcelProperty(value = "材质")
    @Length(max = 100, message = "材质最大长度为100个字符")
    @FillEmptyField
    private String prodInfoMaterial;

    /**
     * 商品属性：功率（W）
     */
    @ExcelProperty(value = "功率")
    @Length(max = 100, message = "功率最大长度为100个字符")
    @FillEmptyField
    private String prodInfoPower;

    /**
     * 商品属性：电压（V）
     */
    @ExcelProperty(value = "电压")
    @Length(max = 100, message = "电压最大长度为100个字符")
    @FillEmptyField
    private String prodInfoVoltage;

    /**
     * 商品属性：容量（L）
     */
    @ExcelProperty(value = "容量")
    @Length(max = 100, message = "容量最大长度为100个字符")
    @FillEmptyField
    private String prodInfoCapacity;

    /**
     * 其他要求
     */
    @ExcelProperty(value = "其他要求")
    @Length(max = 40, message = "其他要求最大长度为40个字符")
    @FillEmptyField
    private String prodInfoOtherRequirements;

    /**
     * 是否具备市场通用性【0否 1是】
     */
    @ExcelProperty(value = "是否具备市场通用性")
    @NotBlank(message = "是否具备市场通用性不能为空")
    private String whetherMarketGenerality;

    /**
     * 是否存在以品牌指定等方式违反招标六项禁令【0否 1是】
     */
    @ExcelProperty(value = "是否存在以品牌指定等方式违反招标六项禁令")
    @NotBlank(message = "是否存在以品牌指定等方式违反招标六项禁令不能为空")
    @Pattern(regexp = "^否$", message = "该商品以品牌指定等方式违反招标六项禁令，禁止提交！")
    private String whetherViolateTenderBan;

    /**
     * 商品来源
     */
    @ExcelProperty(value = "商品来源")
    @Length(max = 20, message = "商品来源最大长度为20个字符")
    @NotBlank(message = "商品来源不能为空")
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @ExcelProperty(value = "链接价格")
    @NotNull(message = "链接价格不能为空")
    private BigDecimal referenceGoodsPrice;

    /**
     * 参考链接
     */
    @ExcelProperty(value = "社会主流电商链接")
    @NotBlank(message = "社会主流电商链接不能为空")
    private String referenceGoodsLink;

//    @Override
//    public void setRowNum(Integer rowNum) {
//        this.rowNum = rowNum;
//    }
//
//    @Override
//    public void setErrorMsg(String errorMsg) {
//        this.errorMsg = errorMsg;
//    }

    public void setProdInfoName(String prodInfoName) {
        if (StringUtils.isNotBlank(prodInfoName)) {
            this.prodInfoName = MyStringUtils.characterEscapeReplace(prodInfoName.trim());
        }
    }

    public void setProdInfoGoodsType(String prodInfoGoodsType) {
        if (StringUtils.isNotBlank(prodInfoGoodsType)) {
            this.prodInfoGoodsType = MyStringUtils.characterEscapeReplace(prodInfoGoodsType.trim());
        }
    }

    public void setMdgCatCode(String mdgCatCode) {
        if (StringUtils.isNotBlank(mdgCatCode)) {
            this.mdgCatCode = MyStringUtils.characterEscapeReplace(mdgCatCode.trim());
        }
    }

    public void setMdgCatName(String mdgCatName) {
        if (StringUtils.isNotBlank(mdgCatName)) {
            this.mdgCatName = MyStringUtils.characterEscapeReplace(mdgCatName.trim());
        }
    }

    public void setProdInfoBrand(String prodInfoBrand) {
        if (StringUtils.isNotBlank(prodInfoBrand)) {
            this.prodInfoBrand = MyStringUtils.characterEscapeReplace(prodInfoBrand.trim());
        }
    }

    public void setProdInfoModel(String prodInfoModel) {
        if (StringUtils.isNotBlank(prodInfoModel)) {
            this.prodInfoModel = MyStringUtils.characterEscapeReplace(prodInfoModel.trim());
        }
    }

    public void setProdInfoSpecifications(String prodInfoSpecifications) {
        if (StringUtils.isNotBlank(prodInfoSpecifications)) {
            this.prodInfoSpecifications = MyStringUtils.characterEscapeReplace(prodInfoSpecifications.trim());
        }
    }

    public void setProdInfoUnit(String prodInfoUnit) {
        if (StringUtils.isNotBlank(prodInfoUnit)) {
            this.prodInfoUnit = MyStringUtils.characterEscapeReplace(prodInfoUnit.trim());
        }
    }

    public void setProdInfoPackingSize(String prodInfoPackingSize) {
        if (StringUtils.isNotBlank(prodInfoPackingSize)) {
            this.prodInfoPackingSize = MyStringUtils.characterEscapeReplace(prodInfoPackingSize.trim());
        }
    }

    public void setProdInfoColor(String prodInfoColor) {
        if (StringUtils.isNotBlank(prodInfoColor)) {
            this.prodInfoColor = MyStringUtils.characterEscapeReplace(prodInfoColor.trim());
        }
    }

    public void setProdInfoWeight(String prodInfoWeight) {
        if (StringUtils.isNotBlank(prodInfoWeight)) {
            this.prodInfoWeight = MyStringUtils.characterEscapeReplace(prodInfoWeight.trim());
        }
    }

    public void setProdInfoMaterial(String prodInfoMaterial) {
        if (StringUtils.isNotBlank(prodInfoMaterial)) {
            this.prodInfoMaterial = MyStringUtils.characterEscapeReplace(prodInfoMaterial.trim());
        }
    }

    public void setProdInfoPower(String prodInfoPower) {
        if (StringUtils.isNotBlank(prodInfoPower)) {
            this.prodInfoPower = MyStringUtils.characterEscapeReplace(prodInfoPower.trim());
        }
    }

    public void setProdInfoVoltage(String prodInfoVoltage) {
        if (StringUtils.isNotBlank(prodInfoVoltage)) {
            this.prodInfoVoltage = MyStringUtils.characterEscapeReplace(prodInfoVoltage.trim());
        }
    }

    public void setProdInfoCapacity(String prodInfoCapacity) {
        if (StringUtils.isNotBlank(prodInfoCapacity)) {
            this.prodInfoCapacity = MyStringUtils.characterEscapeReplace(prodInfoCapacity.trim());
        }
    }

    public void setProdInfoOtherRequirements(String prodInfoOtherRequirements) {
        if (StringUtils.isNotBlank(prodInfoOtherRequirements)) {
            this.prodInfoOtherRequirements = MyStringUtils.characterEscapeReplace(prodInfoOtherRequirements.trim());
        }
    }

    public void setWhetherMarketGenerality(String whetherMarketGenerality) {
        if (StringUtils.isNotBlank(whetherMarketGenerality)) {
            this.whetherMarketGenerality = MyStringUtils.characterEscapeReplace(whetherMarketGenerality.trim());
        }
    }

    public void setWhetherViolateTenderBan(String whetherViolateTenderBan) {
        if (StringUtils.isNotBlank(whetherViolateTenderBan)) {
            this.whetherViolateTenderBan = MyStringUtils.characterEscapeReplace(whetherViolateTenderBan.trim());
        }
    }

    public void setReferenceGoodsPlatform(String referenceGoodsPlatform) {
        this.referenceGoodsPlatform = referenceGoodsPlatform;
    }

    public void setReferenceGoodsPrice(BigDecimal referenceGoodsPrice) {
        this.referenceGoodsPrice = referenceGoodsPrice;
    }

    public void setReferenceGoodsLink(String referenceGoodsLink) {
        if (StringUtils.isNotBlank(referenceGoodsLink)) {
            this.referenceGoodsLink = MyStringUtils.characterEscapeReplace(referenceGoodsLink.trim());
        }
    }
}
