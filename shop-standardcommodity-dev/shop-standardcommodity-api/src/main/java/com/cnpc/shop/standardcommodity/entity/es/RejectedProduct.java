package com.cnpc.shop.standardcommodity.entity.es;

import com.cnpc.shop.standardcommodity.vo.needsrequest.NeedsRequestThirdProductListVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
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
 * @description  拒绝商品库
 * @date Created in 2025/1/7 16:02
 * @modified by ***
 */
@Data
@ApiModel(value = "被拒绝的商品库")
@IndexName(value = "rejected_product")
@Settings(shardsNum = 6, replicasNum = 1)
public class RejectedProduct {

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
     * 第三方商品表id
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    @ApiModelProperty(value="第三方商品表id")
    private String thirdPartyProductId;

    /**
     * 第三方数据来源
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * 第三方商品品牌
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="第三方商品品牌")
    private String thirdPartyProductBrand;

    /**
     * 需求提报第三方商品信息id
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    @ApiModelProperty(value="需求提报第三方商品信息id")
    private Long needsRequestThirdProductId;

    /**
     * 提报单号
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * mdg（A码）主表ID
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    @ApiModelProperty(value="mdg（A码）主表ID")
    private Long mdgCategoryId;

    /**
     * mdg（A码）分类编码
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdg（A码）分类编码")
    private String mdgCatCode;

    /**
     * mdg（A码）分类名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdg（A码）分类名称")
    private String mdgCatName;

    /**
     * mdg（A码）基本计量单位代码
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdg（A码）基本计量单位代码")
    private String mdgUnitCode;

    /**
     * mdg（A码）基本计量单位描述
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdg（A码）基本计量单位描述")
    private String mdgUnit;

    /**
     * mdg（A码）产品特性 json
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdg（A码）产品特性 json")
    private String mdgCategoryAttributiveJson;

    /**
     * mdm（8位码）主表id
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    @ApiModelProperty(value="mdm（8位码）主表id")
    private Long mdmId;

    /**
     * mdm（8位码）分类编码
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdm（8位码）分类编码")
    private String mdmCatCode;

    /**
     * mdm（8位码）分类名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdm（8位码）分类名称")
    private String mdmCatName;

    /**
     * mdm（8位码）基本计量单位
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdm（8位码）基本计量单位")
    private String mdmUnitCode;

    /**
     * mdm（8位码）基本计量单位描述
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdm（8位码）基本计量单位描述")
    private String mdmUnit;

    /**
     * mdm（8位码）产品特性 json
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="mdm（8位码）产品特性 json")
    private String mdmCategoryAttributiveJson;

    /**
     * MDM信息
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value = "MDM信息")
    private String mdmInfo;

    /**
     * MDG信息
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value = "MDG信息")
    private String mdgInfo;

    /**
     * 提报类型 1有商品填报 2第三方商品池无商品填报
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    @ApiModelProperty(value="提报类型 1有商品填报 2第三方商品池无商品填报")
    private String submissionType;

    /**
     * 无商品填报：参考商品链接
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="无商品填报：参考商品链接")
    private String referenceGoodsLink;

    /**
     * 无商品填报：商品来源
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * 价格
     */
    @ApiModelProperty(value="价格")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal referenceGoodsPrice;

    /**
     * 商品属性：物资分类
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：分类编码
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：所属品牌
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：所属品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量（g）
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：重量（g）")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率（W）
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：功率（W）")
    private String prodInfoPower;

    /**
     * 商品属性：电压（V）
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：电压（V）")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量（L）
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：容量（L）")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 商品属性：短描述
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="商品属性：短描述")
    private String prodInfoDescription;

    /**
     * 填报人
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="填报人")
    private String createUserFullName;

    /**
     * 填报人部门
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="填报人部门")
    private String createUserDeptName;

    /**
     * 提报人联系方式
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="提报人联系方式")
    private String createUserPhone;

    /**
     * 审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回
     */
    @IndexField(fieldType = FieldType.KEYWORD)
    @ApiModelProperty(value="审核状态:-2.已取消  -1.电商管理员已拒绝，0,未提交，1.已提交，11.电商管理员已提交 ,21.运营专员通过，22.运营专员拒绝，23.运营专员驳回")
    private String submitState;

    /**
     * 业务员提交(审核)日期
     */
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value="业务员提交(审核)日期")
    private LocalDateTime reporterSubmitDate;

    /**
     * 电商管理员审核备注
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="电商管理员审核备注")
    private String enterpriseAuditRemark;

    /**
     * 电商管理员简称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="电商管理员简称")
    private String enterpriseSubmitUser;

    /**
     * 电商管理员全称
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="电商管理员全称")
    private String enterpriseSubmitUserFullName;

    /**
     * 电商管理员提交(审核)日期
     */
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value="电商管理员提交(审核)日期")
    private LocalDateTime enterpriseSubmitDate;

    /**
     * 拒绝时间
     */
    @ApiModelProperty(value="拒绝时间")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime rejectionTime;

    /**
     * 拒绝原因
     */
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_MAX_WORD, fieldData = true)
    @ApiModelProperty(value="拒绝原因")
    private String refusalCause;

    /**
     * 相当于业务key:businessKey
     */
    @ApiModelProperty(value = "相当于业务key:businessKey")
    @IndexField(fieldType = FieldType.KEYWORD)
    private Long businessKey;

    /**
     * 状态 1生效 2已提出
     */
    @ApiModelProperty(value = "状态 1生效 2已提出")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String state;

    /**
     * 审核人全名
     */
    @IndexField(exist = false)
    @ApiModelProperty(value = "审核人全名")
    private String undertakerFullName;

    /**
     * 审核日期
     */
    @IndexField(exist = false)
    @ApiModelProperty(value = "审核日期")
    private LocalDateTime undertakerTime;

    /**
     * 运营人员审核备注
     */
    @IndexField(exist = false)
    @ApiModelProperty(value="运营人员审核备注")
    private String operationAuditRemark;

    /**
     * 运营人员商品备注
     */
    @IndexField(exist = false)
    @ApiModelProperty(value="运营人员商品备注")
    private String operationRemark;

    /**
     * 第三方商品信息
     */
    @IndexField(exist = false)
    @ApiModelProperty(value = "第三方商品信息")
    private NeedsRequestThirdProductListVO needsRequestThirdProductListVO;
}
