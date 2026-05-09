package com.cnpc.shop.standardcommodity.query;

import com.cnpc.shop.standardcommodity.enums.WhetherEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.ToString;
import com.cnpc.shop.standardcommodity.util.MyStringUtils;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Created by liu2Yuan
 * @description  运营机构业务分页查询参数
 * @date Created in 2024/12/28 10:47
 * @modified by ***
 */
@Getter
@ToString
public class OperationProductQuery {

    /**
     * 部门id
     */
    @ApiModelProperty(value = "部门id")
    private Integer deptId;

    /**
     * 业务员提报时间
     */
    @ApiModelProperty(value = "业务员提报时间")
    private LocalDateTime reporterSubmitDateStart;

    /**
     * 业务员提报时间
     */
    @ApiModelProperty(value = "业务员提报时间")
    private LocalDateTime reporterSubmitDateEnd;

    /**
     * 需求汇总审核时间
     */
    @ApiModelProperty(value = "需求汇总审核时间")
    private LocalDateTime auditTimeDateStart;

    /**
     * 需求汇总审核时间
     */
    @ApiModelProperty(value = "需求汇总审核时间")
    private LocalDateTime auditTimeDateEnd;

    /**
     * 运营人员审核通过时间
     */
    @ApiModelProperty(value = "运营人员审核通过时间")
    private LocalDateTime undertakerTimeStart;

    /**
     * 运营人员审核通过时间
     */
    @ApiModelProperty(value = "运营人员审核通过时间")
    private LocalDateTime undertakerTimeEnd;

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审核状态")
    @Null(message = "审核状态不允许有值")
    private String auditState;

    /**
     * 运营人员Id
     */
    @ApiModelProperty(value="运营人员Id")
    private Integer undertakerId;

    /**
     * 查询的审核状态
     */
    @ApiModelProperty(value = "查询的审核状态")
    @Null(message = "查询的审核状态不允许有值")
    private List<String> eqStatuses;

    /**
     * 不查询的审核状态
     */
    @ApiModelProperty(value = "不查询的审核状态")
    @Null(message = "不查询的审核状态不允许有值")
    private List<String> neStatuses;

    /**
     * 分页类型
     */
    @ApiModelProperty(value = "分页类型")
    @NotNull(message = "状态不允许为空")
    private String pageType;

    /**
     * 商品汇总项
     */
    @ApiModelProperty(value = "商品汇总项")
    @Null(message = "商品汇总项不允许有值")
    private List<String> fieldList;

    /**
     * 是否是导出
     */
    @ApiModelProperty(value = "是否已导出")
    private String isExported;

//    /**
//     * 导出批次号
//     */
//    @ApiModelProperty(value = "导出批次号")
//    private String exportBatchCode;

    /**
     * 导出数据id集合
     */
    @ApiModelProperty(value = "导出数据id集合")
    private List<Long> requestIds;

    /**
     * 提报单号
     */
    @ApiModelProperty(value="提报单号")
    private String purchaseRecord;

    /**
     * 第三方商品名称
     */
    @ApiModelProperty(value = "第三方数据来源")
    private String thirdPartyProductSource;

    /**
     * 第三方品牌名称
     */
    @ApiModelProperty(value = "第三方品牌名称")
    private String thirdPartyProductBrand;

    /**
     * 无商品填报：商品来源
     */
    @ApiModelProperty(value="无商品填报：商品来源")
    private String referenceGoodsPlatform;

    /**
     * mdg（A码）分类编码集合
     */
    @ApiModelProperty(value = "mdg（A码）分类编码集合")
    private String mdgCodes;

    /**
     * mdg产品特性
     */
    @ApiModelProperty(value = "mdg产品特性")
    private String mdgCategoryAttributiveJson;

    /**
     * 商品属性：物资分类
     */
    @ApiModelProperty(value = "商品属性：物资分类")
    private String prodInfoGoodsType;

    /**
     * 商品属性：物资分类字典值
     */
    @ApiModelProperty(value="商品属性：物资分类字典值")
    private String prodInfoGoodsTypeDict;

    /**
     * 商品属性：分类编码
     */
    @ApiModelProperty(value = "商品属性：分类编码")
    private String prodInfoGoodsTypeCode;

    /**
     * 商品属性：分类名称
     */
    @ApiModelProperty(value = "商品属性：分类名称")
    private String prodInfoGoodsTypeName;

    /**
     * 商品属性：条形码
     */
    @ApiModelProperty(value = "商品属性：条形码")
    private String prodInfoBarCode;

    /**
     * 商品属性：商品名称
     */
    @ApiModelProperty(value = "商品属性：商品名称")
    private String prodInfoName;

    /**
     * 商品属性：品牌
     */
    @ApiModelProperty(value = "商品属性：品牌")
    private String prodInfoBrand;

    /**
     * 商品属性：型号
     */
    @ApiModelProperty(value = "型号")
    private String prodInfoModel;

    /**
     * 商品属性：产品规格
     */
    @ApiModelProperty(value = "产品规格")
    private String prodInfoSpecifications;

    /**
     * 商品属性：计量单位
     */
    @ApiModelProperty(value = "计量单位")
    private String prodInfoUnit;

    /**
     * 商品属性：包装规格
     */
    @ApiModelProperty(value = "商品属性：包装规格")
    private String prodInfoPackingSize;

    /**
     * 商品属性：颜色
     */
    @ApiModelProperty(value = "商品属性：颜色")
    private String prodInfoColor;

    /**
     * 商品属性：重量
     */
    @ApiModelProperty(value = "商品属性：重量")
    private String prodInfoWeight;

    /**
     * 商品属性：材质
     */
    @ApiModelProperty(value = "商品属性：材质")
    private String prodInfoMaterial;

    /**
     * 商品属性：功率
     */
    @ApiModelProperty(value = "商品属性：功率")
    private String prodInfoPower;

    /**
     * 商品属性：电压
     */
    @ApiModelProperty(value = "商品属性：电压")
    private String prodInfoVoltage;

    /**
     * 商品属性：容量
     */
    @ApiModelProperty(value = "商品属性：容量")
    private String prodInfoCapacity;

    /**
     * 商品属性：其他要求
     */
    @ApiModelProperty(value = "商品属性：其他要求")
    private String prodInfoOtherRequirements;

    /**
     * 是否查合并信息
     */
    @ApiModelProperty(value = "是否查合并信息：0否 1是")
    private String queryMerge;

    /**
     * 合并层级
     */
    @ApiModelProperty(value = "合并层级")
    private List<Integer> mergeLevels;

    /**
     * 当前合并层级
     */
    @ApiModelProperty(value = "当前合并层级")
    private Integer mergeLevel;

    /**
     * 评审批次
     */
    @ApiModelProperty(value="评审批次")
    private String evaluationBatchCode;

    /**
     * 评审状态:0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理
     */
    @ApiModelProperty(value = "评审状态:0.处理中，1.通过，2.存疑，3.驳回后再次提交待处理")
    private String evaluationState;

    /**
     * 是否评审非存疑商品
     */
    @ApiModelProperty(value = "是否评审非存疑商品:1.是")
    private String evaluationNoQuestion;

    /**
     * 是否有A码:0否 1.是
     */
    @ApiModelProperty(value = "是否有A码:0否 1.是")
    private String alphaCodeHave;

//    /**
//     * 是否只查询id集合
//     */
//    @ApiModelProperty(value = "是否只查询id集合分页。0否 1是")
//    private String onlyQueryId = WhetherEnum.NO.getCode();

    /**
     * 评审批次号是否为空
     */
    @ApiModelProperty(value = "评审批次号是否为空。0否 1是")
    private String checkEvaluationBatchCode;

    /**
     * 是否使用评审序号排序
     */
    @ApiModelProperty(value = "是否使用评审序号排序:1是")
    private String reviewNoSort;

    /**
     * 存疑标记 0否 1是
     */
    @ApiModelProperty(value = "存疑标记 0否 1是")
    private String doubtfulFlag;

    /**
     * 当前登陆人用户名
     */
    @ApiModelProperty(value = "当前登陆人用户名")
    private String currentUsername;

    /**
     * mdg大类集合
     */
    @ApiModelProperty(value = "mdg大类集合")
    private List<String> mdgTopCatCodes;

    /**
     * 评审批次列表
     */
    @ApiModelProperty(value="评审批次列表")
    private List<String> evaluationBatchCodeList;

    @ApiModelProperty(value="填报人部门")
    private String createUserDeptName;

    @ApiModelProperty(value="组长单位批次导出标识：1.代提报，2.已提报，3.工装部驳回")
    private String leaderUnitBatchExportFlag;

    @ApiModelProperty(value="导出批次code")
    private String batchCode;
    @ApiModelProperty(value="导出批次状态")
    private String state;
    @ApiModelProperty(value="导出批次名称")
    private String batchName;

    @ApiModelProperty(value = "排序字段")
    @Null(message = "排序字段不能传值")
    private String sortColumn;

    @ApiModelProperty(value="组长单位公示状态:52-公示中;53-公示未通过；54-公示通过")
    private String publicityState;

    @ApiModelProperty(value="发布批次商品类型：0.不通过,1.通过")
    private String publicBatchRequestType;

    /**
     * 是否重复商品
     */
    @ApiModelProperty(value="排重查看标识")
    private String repeatedFlag;

    /**
     * 审核记录开始时间
     */
    @ApiModelProperty(value = "审核记录开始时间")
    private LocalDateTime processStartTime;

    /**
     * 审核记录结束时间
     */
    @ApiModelProperty(value = "审核记录结束时间")
    private LocalDateTime processEndTime;

    /**
     * 审核状态
     */
    @ApiModelProperty(value = "审批记录中对应审核状态")
    private String auditStatus;

    /**
     * 品类组id
     */
    @ApiModelProperty(value = "品类组id")
    private List<Long> categoryReviewTeamIdList;

    /**
     * mdg（A码）分类编码
     */
    @ApiModelProperty(value = "mdg（A码）分类编码")
    private List<String> mdgCatCodes;

    /**
     * 评审批次成员id
     */
    @ApiModelProperty(value = "评审批次成员id")
    private Long memberId;

    public void setMdgCatCodes(List<String> mdgCatCodes) {
        this.mdgCatCodes = mdgCatCodes;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public void setCategoryReviewTeamIdList(List<Long> categoryReviewTeamIdList) {
        this.categoryReviewTeamIdList = categoryReviewTeamIdList;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public void setRepeatedFlag(String repeatedFlag) {
        this.repeatedFlag = repeatedFlag;
    }

    public void setProcessStartTime(LocalDateTime processStartTime) {
        this.processStartTime = processStartTime;
    }

    public void setProcessEndTime(LocalDateTime processEndTime) {
        this.processEndTime = processEndTime;
    }

    public void setReporterSubmitDateStart(LocalDateTime reporterSubmitDateStart) {
        this.reporterSubmitDateStart = reporterSubmitDateStart;
    }

    public void setReporterSubmitDateEnd(LocalDateTime reporterSubmitDateEnd) {
        this.reporterSubmitDateEnd = reporterSubmitDateEnd;
    }

    public void setAuditTimeDateStart(LocalDateTime reporterSubmitDateStart) {
        this.auditTimeDateStart = reporterSubmitDateStart;
    }

    public void setAuditTimeDateEnd(LocalDateTime reporterSubmitDateEnd) {
        this.auditTimeDateEnd = reporterSubmitDateEnd;
    }

    public void setUndertakerTimeStart(LocalDateTime undertakerTimeStart) {
        this.undertakerTimeStart = undertakerTimeStart;
    }

    public void setUndertakerTimeEnd(LocalDateTime undertakerTimeEnd) {
        this.undertakerTimeEnd = undertakerTimeEnd;
    }

    public void setAuditState(String auditState) {
        this.auditState = auditState;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setUndertakerId(Integer undertakerId) {
        this.undertakerId = undertakerId;
    }

    public void setEqStatuses(List<String> eqStatuses) {
        this.eqStatuses = eqStatuses;
    }

    public void setNeStatuses(List<String> neStatuses) {
        this.neStatuses = neStatuses;
    }

    public void setPageType(String pageType) {
        this.pageType = pageType;
    }

    public void setFieldList(List<String> fieldList) {
        this.fieldList = fieldList;
    }

    public void setIsExported(String isExported) {
        this.isExported = isExported;
    }

    public void setRequestIds(List<Long> requestIds) {
        this.requestIds = requestIds;
    }

    public void setPurchaseRecord(String purchaseRecord) {
        this.purchaseRecord = purchaseRecord;
    }

    public void setThirdPartyProductSource(String thirdPartyProductSource) {
        this.thirdPartyProductSource = thirdPartyProductSource;
    }

    public void setThirdPartyProductBrand(String thirdPartyProductBrand) {
        this.thirdPartyProductBrand = thirdPartyProductBrand;
    }

    public void setReferenceGoodsPlatform(String referenceGoodsPlatform) {
        this.referenceGoodsPlatform = referenceGoodsPlatform;
    }

    public void setMdgCodes(String mdgCodes) {
        this.mdgCodes = mdgCodes;
    }



    public void setMdgCategoryAttributiveJson(String mdgCategoryAttributiveJson) {
        this.mdgCategoryAttributiveJson = mdgCategoryAttributiveJson;
    }

    public void setProdInfoGoodsType(String prodInfoGoodsType) {
        this.prodInfoGoodsType = MyStringUtils.characterEscapeReplace(prodInfoGoodsType);
    }

    public void setProdInfoGoodsTypeDict(String prodInfoGoodsTypeDict) {
        this.prodInfoGoodsTypeDict = MyStringUtils.characterEscapeReplace(prodInfoGoodsTypeDict);
    }

    public void setProdInfoGoodsTypeCode(String prodInfoGoodsTypeCode) {
        this.prodInfoGoodsTypeCode = MyStringUtils.characterEscapeReplace(prodInfoGoodsTypeCode);
    }

    public void setProdInfoGoodsTypeName(String prodInfoGoodsTypeName) {
        this.prodInfoGoodsTypeName = MyStringUtils.characterEscapeReplace(prodInfoGoodsTypeName);
    }

    public void setProdInfoBarCode(String prodInfoBarCode) {
        this.prodInfoBarCode = MyStringUtils.characterEscapeReplace(prodInfoBarCode);
    }

    public void setProdInfoName(String prodInfoName) {
        this.prodInfoName = MyStringUtils.characterEscapeReplace(prodInfoName);
    }

    public void setProdInfoBrand(String prodInfoBrand) {
        this.prodInfoBrand = MyStringUtils.characterEscapeReplace(prodInfoBrand);
    }

    public void setProdInfoModel(String prodInfoModel) {
        this.prodInfoModel = MyStringUtils.characterEscapeReplace(prodInfoModel);
    }

    public void setProdInfoSpecifications(String prodInfoSpecifications) {
        this.prodInfoSpecifications = MyStringUtils.characterEscapeReplace(prodInfoSpecifications);
    }

    public void setProdInfoUnit(String prodInfoUnit) {
        this.prodInfoUnit = MyStringUtils.characterEscapeReplace(prodInfoUnit);
    }

    public void setProdInfoPackingSize(String prodInfoPackingSize) {
        this.prodInfoPackingSize = MyStringUtils.characterEscapeReplace(prodInfoPackingSize);
    }

    public void setProdInfoColor(String prodInfoColor) {
        this.prodInfoColor = MyStringUtils.characterEscapeReplace(prodInfoColor);
    }

    public void setProdInfoWeight(String prodInfoWeight) {
        this.prodInfoWeight = MyStringUtils.characterEscapeReplace(prodInfoWeight);
    }

    public void setProdInfoMaterial(String prodInfoMaterial) {
        this.prodInfoMaterial = MyStringUtils.characterEscapeReplace(prodInfoMaterial);
    }

    public void setProdInfoPower(String prodInfoPower) {
        this.prodInfoPower = MyStringUtils.characterEscapeReplace(prodInfoPower);
    }

    public void setProdInfoVoltage(String prodInfoVoltage) {
        this.prodInfoVoltage = MyStringUtils.characterEscapeReplace(prodInfoVoltage);
    }

    public void setProdInfoCapacity(String prodInfoCapacity) {
        this.prodInfoCapacity = MyStringUtils.characterEscapeReplace(prodInfoCapacity);
    }

    public void setProdInfoOtherRequirements(String prodInfoOtherRequirements) {
        this.prodInfoOtherRequirements = MyStringUtils.characterEscapeReplace(prodInfoOtherRequirements);
    }

    public void setQueryMerge(String queryMerge) {
        this.queryMerge = queryMerge;
    }

    public void setMergeLevels(List<Integer> mergeLevels) {
        this.mergeLevels = mergeLevels;
    }

    public void setMergeLevel(Integer mergeLevel) {
        this.mergeLevel = mergeLevel;
    }

    public void setEvaluationBatchCode(String evaluationBatchCode) {
        this.evaluationBatchCode = evaluationBatchCode;
    }

    public void setEvaluationState(String evaluationState) {
        this.evaluationState = evaluationState;
    }

    public void setEvaluationNoQuestion(String evaluationNoQuestion) {
        this.evaluationNoQuestion = evaluationNoQuestion;
    }

//    public void setOnlyQueryId(String onlyQueryId) {
//        this.onlyQueryId = onlyQueryId;
//    }

    public void setCheckEvaluationBatchCode(String checkEvaluationBatchCode) {
        this.checkEvaluationBatchCode = checkEvaluationBatchCode;
    }

    public void setReviewNoSort(String reviewNoSort) {
        this.reviewNoSort = reviewNoSort;
    }

    public void setDoubtfulFlag(String doubtfulFlag) {
        this.doubtfulFlag = doubtfulFlag;
    }

    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
    }

    public void setEvaluationBatchCodeList(List<String> evaluationBatchCodeList) {
        this.evaluationBatchCodeList = evaluationBatchCodeList;
    }

    public void setCreateUserDeptName(String createUserDeptName) {
        this.createUserDeptName = createUserDeptName;
    }

    public void setLeaderUnitBatchExportFlag(String leaderUnitBatchExportFlag) {
        this.leaderUnitBatchExportFlag = leaderUnitBatchExportFlag;
    }

    public void setBatchCode(String batchCode) {
        this.batchCode = batchCode;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setBatchName(String batchName) {
        this.batchName = batchName;
    }

    public void setAlphaCodeHave(String alphaCodeHave) {
        this.alphaCodeHave = alphaCodeHave;
    }

    public void setSortColumn(String sortColumn) {
        this.sortColumn = sortColumn;
    }

    public void setMdgTopCatCodes(List<String> mdgTopCatCodes) {
        this.mdgTopCatCodes = mdgTopCatCodes;
    }

    public void setPublicityState(String publicityState) {
        this.publicityState = publicityState;
    }

    public void setPublicBatchRequestType(String publicBatchRequestType) {
        this.publicBatchRequestType = publicBatchRequestType;
    }
}
