package com.cnpc.shop.standardcommodity.entity.es;

import com.cnpc.shop.standardcommodity.vo.AttributiveValueMember;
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
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description 中石油mdm商品库
 * @date Created in 2024/12/26 14:42
 * @modified by ***
 */
@Data
@Accessors(chain = true)
@IndexName(value = "cnpc_mdm_product")
@Settings(shardsNum = 6, replicasNum = 1)
public class CnpcMdmProduct {

    /**
     * id
     */
    @ApiModelProperty(value = "主键")
    @IndexId(type = IdType.NONE)
    private String id;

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
     * A码商品sku(A码物料编码)
     */
    @ApiModelProperty(value="A码商品sku(物料编码)")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String mdgSku;

    /**
     * cnpc商品编码
     */
    @ApiModelProperty(value = "cnpc商品编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String cnpcProductCode;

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
     * 状态 1上架 0下架 2暂不上架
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

    /**     * 调价批次号     */
    @ApiModelProperty(value="调价批次号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String adjustBatchCode;

    /**     * 评审批次号     */
    @ApiModelProperty(value="评审批次号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String evaluationBatchCode;

    /**     * 发布批次号     */
    @ApiModelProperty(value="发布批次号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String publishBatchCode;

    /**
     * 发布批次名称
     */
    @ApiModelProperty(value="发布批次名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String publishBatchName;

    /**
     * 下架原因
     */
    @ApiModelProperty(value="下架原因")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String removeRemark;

    @ApiModelProperty("提报单位名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String submitUnitName;

    @ApiModelProperty("提报单位编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    private String submitUnitCode;


    //---------------------------------------商品拓展属性-------------------------------------------

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String prodInfoGoodsType;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value = "商品属性：分类编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value = "商品属性：分类名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String prodInfoGoodsTypeName;

    /**
     * mdg（A码）主表ID
     */
    @ApiModelProperty(value="mdg（A码）主表ID")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value="mdg（A码）分类编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @ApiModelProperty(value="mdg（A码）分类名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位代码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @ApiModelProperty(value="mdg（A码）基本计量单位描述")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @ApiModelProperty(value="mdg（A码）产品特性 json")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdgCategoryAttributiveJson;

    /**
     * 特征属性成员列表
     */
    @IndexField(exist = false)
    @ApiModelProperty(value = "mdg-特征属性成员列表")
    private List<AttributiveValueMember> mdgAttributiveValueMemberList;

    /**
     * mdg短描述
     */
    @ApiModelProperty(value="mdg短描述")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdgShortDescription;

    /**
     * mdg类型名称全路径
     */
    @ApiModelProperty(value="mdg类型名称全路径")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdgInfo;

    /**
     * mdm类型名称全路径
     */
    @ApiModelProperty(value="mdm类型名称全路径")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String mdmInfo;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @ApiModelProperty(value="提报类型 1有商品填报 2第三方商品池无商品填报")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @ApiModelProperty(value="无商品填报：参考商品链接")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String referenceGoodsLink;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value="无商品填报：商品来源")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @ApiModelProperty(value="价格")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal referenceGoodsPrice;

    /**
     * 第三方商品表id
     */
    @ApiModelProperty(value="第三方商品表id")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String thirdPartyProductId;

    /**
     * 第三方数据来源
     */
    @ApiModelProperty(value="第三方数据来源")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String thirdPartyProductSource;

    /**
     * 第三方商品品牌
     */
    @ApiModelProperty(value="第三方商品品牌")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String thirdPartyProductBrand;

    /**
     * 基准价商品json
     */
    @ApiModelProperty(value="基准价商品json")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String auditReferencePriceJson;

    /**
     * 上下架备注
     */
    @ApiModelProperty(value="上下架备注")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT)
    private String shelfStatusNotes;

    /**
     * A码是否冻结：0.否，1.是
     */
    @ApiModelProperty(value = "A码是否冻结：0.否，1.是")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String alphaWhetherFreeze;

    /**
     * 调价状态
     */
    @ApiModelProperty(value="调价状态")
    @IndexField(exist = false)
    private String adjustProcessState;
}
