package com.cnpc.shop.purchaseorder.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;
import org.dromara.easyes.annotation.*;
import org.dromara.easyes.annotation.rely.Analyzer;
import org.dromara.easyes.annotation.rely.FieldType;
import org.dromara.easyes.annotation.rely.IdType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.cnpc.shop.purchaseorder.constant.OverdueStatisticConstant;

/**
 * 超时采购订单 注意，需要使用语句手动创建索引
 *
 * @author yangmingquan
 * @date 2024-11-14 15:45:47
 */
@Getter
@Setter
@RequiredArgsConstructor
@ToString
@EqualsAndHashCode
@Accessors(chain = true)
@IndexName(value = OverdueStatisticConstant.OVERDUE_ORDER_ES_NAME)
@Settings(shardsNum = 6, replicasNum = 1)
public class EsOverduePurchaseOrder {

    /**
     * id
     */
    @IndexId(type = IdType.CUSTOMIZE)
    private String id;

    /**
     * 更新时间
     */
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedTime;

    @ApiModelProperty(value = "采购订单编号")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String purchaseOrderNo;

    @ApiModelProperty(value = "行项目号")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String lineItemNo;

    @ApiModelProperty(value = "订单数据来源")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String dataSource;

    @ApiModelProperty(value = "采购订单来源")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String purchaseOrderSource;

    @ApiModelProperty(value = "采购订单状态")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String purchaseOrderStatus;

    @ApiModelProperty(value = "供应商编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String supplierCode;

    @ApiModelProperty(value = "供应商名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String supplierName;

    @ApiModelProperty(value = "是否内部供应商")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String isInternalSupplier;

    @ApiModelProperty(value = "供应商等级")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String supplierLevel;

    @ApiModelProperty(value = "供应商类型")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String supplierType;

    @ApiModelProperty(value = "国内/进口")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String domesticOrImported;

    @ApiModelProperty(value = "币种")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String currency;

    @ApiModelProperty(value = "订单总金额")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal totalOrderAmount;

    @ApiModelProperty(value = "采购结果类型")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String procurementResultType;

    @ApiModelProperty(value = "采购结果编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String procurementResultNumber;

    @ApiModelProperty(value = "采购方案编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String procurementSchemeNumber;

    @ApiModelProperty(value = "采购方式")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String procurementMethod;

    @ApiModelProperty(value = "采购类别")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String procurementCategory;

    @ApiModelProperty(value = "采购来源")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String procurementSource;

    @ApiModelProperty(value = "寻源方式")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String sourcingMethod;

    @ApiModelProperty(value = "采购模式")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String procurementMode;

    @ApiModelProperty(value = "工作单类型")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String workOrderType;

    @ApiModelProperty(value = "受托单位名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String trusteeUnitName;

    @ApiModelProperty(value = "委托单位名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String entrustingUnitName;

    @ApiModelProperty(value = "地区公司")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String regionCompany;

    @ApiModelProperty(value = "地区公司名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String regionCompanyName;

    @ApiModelProperty(value = "内部组织")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String internalOrganization;

    @ApiModelProperty(value = "内部组织名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String internalOrganizationName;

    @ApiModelProperty(value = "订单创建日期")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreationDate;

    @ApiModelProperty(value = "创建人")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String creator;

    @ApiModelProperty(value = "订单确认日期")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderConfirmationDate;

    @ApiModelProperty(value = "订单取消日期")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCancellationDate;

    @ApiModelProperty(value = "采购计划编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String procurementPlanNumber;

    @ApiModelProperty(value = "采购计划行项目号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String procurementPlanLineItemNumber;

    @ApiModelProperty(value = "框架协议编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String frameworkAgreementNumber;

    @ApiModelProperty(value = "框架协议行项目号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String frameworkAgreementLineItemNumber;

    @ApiModelProperty(value = "物料等级")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String materialLevel;

    @ApiModelProperty(value = "物料分类编码")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String materialCategoryCode;

    @ApiModelProperty(value = "物料分类名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String materialCategoryName;

    @ApiModelProperty(value = "物料编码")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String materialCode;

    @ApiModelProperty(value = "物料描述")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String materialDescription;

    @ApiModelProperty(value = "计量单位")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String measurementUnit;

    @ApiModelProperty(value = "数量")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 10000)
    private BigDecimal quantity;

    @ApiModelProperty(value = "接受数量")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 10000)
    private BigDecimal acceptedQuantity;

    @ApiModelProperty(value = "拒绝数量")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 10000)
    private BigDecimal rejectedQuantity;

    @ApiModelProperty(value = "含税单价")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal taxIncludedUnitPrice;

    @ApiModelProperty(value = "税率")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal taxRate;

    @ApiModelProperty(value = "运费")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal freight;

    @ApiModelProperty(value = "杂费")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal miscellaneousFee;

    @ApiModelProperty(value = "关税")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal tariff;

    @ApiModelProperty(value = "保险费")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal insuranceFee;

    @ApiModelProperty(value = "其他费用")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal otherFees;

    @ApiModelProperty(value = "行项目总价")
    @IndexField(fieldType = FieldType.SCALED_FLOAT, scalingFactor = 100)
    private BigDecimal lineItemTotalPrice;

    @ApiModelProperty(value = "制造商编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String manufacturerCode;

    @ApiModelProperty(value = "制造商名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String manufacturerName;

    @ApiModelProperty(value = "工厂")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String factory;

    @ApiModelProperty(value = "工厂名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String factoryName;

    @ApiModelProperty(value = "库存地点")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String inventoryLocation;

    @ApiModelProperty(value = "库存地点名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String inventoryLocationName;

    @ApiModelProperty(value = "采购结果名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String procurementResultName;

    @ApiModelProperty(value = "草稿时间")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime draftTime;

    @ApiModelProperty(value = "公司代码")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String companyCode;

    @ApiModelProperty(value = "ERP采购订单编号")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String erpPurchaseOrderNumber;

    @ApiModelProperty(value = "合同编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String contractNo;

    @ApiModelProperty(value = "ERP计划编号")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String erpPlanNumber;

    @ApiModelProperty(value = "备注")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String remark;

    @ApiModelProperty(value = "ERP发送时间")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime erpSendTime;

    @ApiModelProperty(value = "审批通过日期", example = "2025-02-17")
    @MultiIndexField(mainIndexField = @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd"),
            otherIndexFields = {@InnerIndexField(suffix = "keyword", fieldType = FieldType.KEYWORD)})
    private LocalDate approvalPassDate;

    @ApiModelProperty(value = "发货日期", example = "2025-02-17")
    @MultiIndexField(mainIndexField = @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd"),
            otherIndexFields = {@InnerIndexField(suffix = "keyword", fieldType = FieldType.KEYWORD)})
    private LocalDate deliveryDate;

    @ApiModelProperty(value = "收货日期", example = "2025-02-17")
    @MultiIndexField(mainIndexField = @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd"),
            otherIndexFields = {@InnerIndexField(suffix = "keyword", fieldType = FieldType.KEYWORD)})
    private LocalDate receiptDate;

    @ApiModelProperty(value = "结算日期", example = "2025-02-17")
    @MultiIndexField(mainIndexField = @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd"),
            otherIndexFields = {@InnerIndexField(suffix = "keyword", fieldType = FieldType.KEYWORD)})
    private LocalDate settlementDate;

    /*超时相关字段------------------------------------------------------*/
    @ApiModelProperty(value = "订单超时日期", example = "2025-02-17")
    @MultiIndexField(mainIndexField = @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd"),
            otherIndexFields = {@InnerIndexField(suffix = "keyword", fieldType = FieldType.KEYWORD)})
    private LocalDate orderTimeoutDate;

    @ApiModelProperty(value = "超时订单标记", example = "1超时订单 2已取消超时订单")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String orderTimeoutFlag;

    @ApiModelProperty(value = "经办人username", example = "admin")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String handledBy;

    @ApiModelProperty(value = "经办人姓名", example = "系统管理员")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String handledByFullName;

    @ApiModelProperty(value = "经办时间")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handledTime;

    @ApiModelProperty(value = "超时原因", example = "人工取消")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String timeoutReason;

    @ApiModelProperty(value = "预计发货时间")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd")
    private LocalDate expectDeliveryTime;

    @ApiModelProperty(value = "超时证明材料等", example = "D://tmp/其他证明材料等.doc")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String supportingDocuments;

    @ApiModelProperty(value = "超时原因备注", example = "其他")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String reasonRemark;

    /*对账相关字段------------------------------------------------------*/
    /** 对账单批次编号 */
    @ApiModelProperty(value = "对账单批次编号", example = "RC20230615001")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String reconciliationBatchCode;

    /** 对账单批次名称 */
    @ApiModelProperty(value = "对账单批次名称", example = "6月采购对账批次")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT, analyzer = Analyzer.IK_MAX_WORD, searchAnalyzer = Analyzer.IK_SMART)
    private String reconciliationBatchName;

    /** 订单对账状态:1.应收订单 2.售后订单(退款) 3.争议订单 4.人工取消订单 */
    @ApiModelProperty(value = "订单对账状态", allowableValues = "1.应收订单, 2.售后订单(退款), 3.争议订单, 4.人工取消订单", example = "1")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String reconciliationStatus;

    /** 订单对账操作用户 */
    @ApiModelProperty(value = "订单对账操作用户", example = "张三")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String reconciliationUserName;

    /** 订单对账操作时间 */
    @ApiModelProperty(value = "订单对账操作时间", example = "2023-06-15 14:30:00")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reconciliationTime;

    /** 沟通类型：1.供应商沟通中、2.采购商沟通中 */
    @ApiModelProperty(value = "沟通类型", allowableValues = "1.供应商沟通中, 2.采购商沟通中", example = "1")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String reconciliationCommunicationType;

    /** 附件 */
    @ApiModelProperty(value = "附件路径", example = "/upload/reconciliation/202306/rc_20230615.zip")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String reconciliationFilePath;

    /** 审核状态：0.不通过 1.通过 */
    @ApiModelProperty(value = "审核状态", allowableValues = "0.不通过, 1.通过", example = "1")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String reconciliationAuditStatus;

    /** 超时天数 */
    @ApiModelProperty(value = "超时天数")
    @IndexField(exist = false)
    private int overdueDays;

    @ApiModelProperty(value = "供应商编码列表")
    @IndexField(exist = false)
    private List<String> supplierCodes;
}
