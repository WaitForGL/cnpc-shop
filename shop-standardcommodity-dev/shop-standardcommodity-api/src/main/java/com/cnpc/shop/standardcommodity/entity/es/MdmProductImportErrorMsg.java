package com.cnpc.shop.standardcommodity.entity.es;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.IndexId;
import org.dromara.easyes.annotation.IndexName;
import org.dromara.easyes.annotation.Settings;
import org.dromara.easyes.annotation.rely.Analyzer;
import org.dromara.easyes.annotation.rely.FieldType;
import org.dromara.easyes.annotation.rely.IdType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Created by liu2Yuan
 * @description 中石油mdm商品库导入错误记录
 * @date Created in 2024/12/26 14:42
 * @modified by ***
 */
@Data
@Accessors(chain = true)
@IndexName(value = "mdm_product_import_error_msg")
@Settings(shardsNum = 6, replicasNum = 1)
public class MdmProductImportErrorMsg {

    /**
     * id
     */
    @ApiModelProperty(value = "主键")
    @IndexId(type = IdType.NONE)
    private String id;

    /**
     * 导入批次号
     */
    @ApiModelProperty(value = "导入批次号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String importBatchCode;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    @IndexField(fieldType = FieldType.KEYWORD, fieldData = true)
    private String createdBy;

    /**
     * 导入失败原因
     */
    @ApiModelProperty(value = "导入失败原因")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String importErrorMsg;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    /**
     * 标包名
     */
    @ApiModelProperty(value = "标包名")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String packageName;

    /**
     * 物资分类
     */
    @ApiModelProperty(value = "物资分类")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String materialClass;

    /**
     * 分类编码
     */
    @ApiModelProperty(value = "分类编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String mdmCatCode;

    /**
     * 分类名称
     */
    @ApiModelProperty(value = "分类名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String mdmCatName;

    /**
     * 商品名称
     */
    @ApiModelProperty(value = "商品名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoName;

    /**
     * 所属品牌
     */
    @ApiModelProperty(value = "所属品牌")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoBrand;

    /**
     * 型号
     */
    @ApiModelProperty(value = "型号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoModel;

    /**
     * 产品规格
     */
    @ApiModelProperty(value = "产品规格")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoSpecifications;

    /**
     * 计量单位
     */
    @ApiModelProperty(value = "计量单位")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoUnit;

    /**
     * 包装规格
     */
    @ApiModelProperty(value = "包装规格")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoPackingSize;

    /**
     * 颜色
     */
    @ApiModelProperty(value = "颜色")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoColor;

    /**
     * 重量（g）
     */
    @ApiModelProperty(value = "重量（g）")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoWeight;

    /**
     * 材质
     */
    @ApiModelProperty(value = "材质")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoMaterial;

    /**
     * 功率（W）
     */
    @ApiModelProperty(value = "功率（W）")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoPower;

    /**
     * 电压（V）
     */
    @ApiModelProperty(value = "电压（V）")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoVoltage;

    /**
     * 容量（L）
     */
    @ApiModelProperty(value = "容量（L）")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoCapacity;

    /**
     * 其它要求
     */
    @ApiModelProperty(value = "其它要求")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoOtherRequirements;

    /**
     * 短描述(申码用)
     */
    @ApiModelProperty(value = "短描述(申码用)")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodInfoDescription;

    /**
     * 基准价格
     */
    @ApiModelProperty(value = "基准价格")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal standardPrice;

    /**
     * 物料编码 唯一标识
     */
    @ApiModelProperty(value = "物料编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String mdmCode;

    /**
     * cnpc商品编码
     */
    @ApiModelProperty(value = "cnpc商品编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String cnpcProductCode;

    /**
     * A码商品sku(A码物料编码)
     */
    @ApiModelProperty(value="A码商品sku(物料编码)")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String mdgSku;

//    /**
//     * A码是否冻结：0.否，1.是
//     */
//    @ApiModelProperty(value="A码是否冻结：0.否，1.是")
//    private String alphaWhetherFreeze;

    /**
     * 批次
     */
    @ApiModelProperty(value = "批次")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String batchCode;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String prodRemark;

    /**
     * 状态 1上架
     */
    @ApiModelProperty(value="状态")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String state;

    /**
     * 商品流水码(提报单号)
     */
    @ApiModelProperty(value="商品流水码(提报单号)")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String purchaseRecordCode;

    /**     * 评审批次号     */
    @ApiModelProperty(value="评审批次号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String evaluationBatchCode;
}
