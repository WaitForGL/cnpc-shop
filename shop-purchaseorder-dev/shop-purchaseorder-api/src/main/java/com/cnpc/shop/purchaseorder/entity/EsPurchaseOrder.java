package com.cnpc.shop.purchaseorder.entity;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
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

/**
 * 采购订单 注意，需要使用语句手动创建索引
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
@IndexName(value = "purchase_order")
@Settings(shardsNum = 6, replicasNum = 1)
@ExcelIgnoreUnannotated
@HeadFontStyle(fontName = "微软雅黑", fontHeightInPoints = 12)
@HeadStyle(horizontalAlignment = com.alibaba.excel.enums.poi.HorizontalAlignmentEnum.CENTER, fillForegroundColor = (short) 9)
public class EsPurchaseOrder {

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
    @ExcelProperty(value = "采购订单编号")
    @ColumnWidth(20)
    private String purchaseOrderNo;

    @ApiModelProperty(value = "行项目号")
    @ExcelProperty(value = "行项目号")
    @ColumnWidth(15)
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
    @ExcelProperty(value = "采购订单状态")
    @ColumnWidth(20)
    private String purchaseOrderStatus;

    @ApiModelProperty(value = "供应商编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    @ExcelProperty(value = "供应商编码")
    @ColumnWidth(15)
    private String supplierCode;

    @ApiModelProperty(value = "供应商名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String supplierName;

    @ApiModelProperty(value = "第三方商品编码")
    @IndexField(fieldType = FieldType.KEYWORD)
    @ExcelProperty(value = "第三方商品编码")
    @ColumnWidth(15)
    private String supplierSku;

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
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String procurementResultNumber;

    @ApiModelProperty(value = "采购方案编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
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
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String trusteeUnitName;

    @ApiModelProperty(value = "委托单位名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String entrustingUnitName;

    @ApiModelProperty(value = "地区公司")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String regionCompany;

    @ApiModelProperty(value = "地区公司名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String regionCompanyName;

    @ApiModelProperty(value = "内部组织")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String internalOrganization;

    @ApiModelProperty(value = "内部组织名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String internalOrganizationName;

    @ApiModelProperty(value = "订单创建日期")
    @IndexField(fieldType = FieldType.DATE,
            dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreationDate;

    @ApiModelProperty(value = "创建人")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String creator;

    @ApiModelProperty(value = "订单确认日期")
    @IndexField(fieldType = FieldType.DATE,
            dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty(value = "订单确认日期", format = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(25)
    private LocalDateTime orderConfirmationDate;

    @ApiModelProperty(value = "订单取消日期")
    @IndexField(fieldType = FieldType.DATE,
            dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCancellationDate;

    @ApiModelProperty(value = "采购计划编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String procurementPlanNumber;

    @ApiModelProperty(value = "采购计划行项目号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String procurementPlanLineItemNumber;

    @ApiModelProperty(value = "框架协议编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String frameworkAgreementNumber;

    @ApiModelProperty(value = "框架协议行项目号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String frameworkAgreementLineItemNumber;

    @ApiModelProperty(value = "物料等级")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String materialLevel;

    @ApiModelProperty(value = "物料分类编码")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String materialCategoryCode;

    @ApiModelProperty(value = "物料分类名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String materialCategoryName;

    @ApiModelProperty(value = "物料编码")
    @IndexField(fieldType = FieldType.KEYWORD)
    @ExcelProperty(value = "物料编码")
    @ColumnWidth(15)
    private String materialCode;

    @ApiModelProperty(value = "物料描述")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    @ExcelProperty(value = "物料描述")
    @ColumnWidth(60)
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
    @ExcelProperty(value = "行项目总价")
    @ColumnWidth(15)
    private BigDecimal lineItemTotalPrice;

    @ApiModelProperty(value = "制造商编码")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String manufacturerCode;

    @ApiModelProperty(value = "制造商名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String manufacturerName;

    @ApiModelProperty(value = "工厂")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String factory;

    @ApiModelProperty(value = "工厂名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String factoryName;

    @ApiModelProperty(value = "库存地点")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String inventoryLocation;

    @ApiModelProperty(value = "库存地点名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String inventoryLocationName;

    @ApiModelProperty(value = "采购结果名称")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String procurementResultName;

    @ApiModelProperty(value = "草稿时间")
    @IndexField(fieldType = FieldType.DATE,
            dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime draftTime;

    @ApiModelProperty(value = "公司代码")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String companyCode;

    @ApiModelProperty(value = "ERP采购订单编号")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String erpPurchaseOrderNumber;

    @ApiModelProperty(value = "合同编号")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String contractNo;

    @ApiModelProperty(value = "ERP计划编号")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String erpPlanNumber;

    @ApiModelProperty(value = "备注")
    @IndexField(fieldType = FieldType.KEYWORD_TEXT,
            analyzer = Analyzer.IK_MAX_WORD,
            searchAnalyzer = Analyzer.IK_SMART)
    private String remark;

    @ApiModelProperty(value = "ERP发送时间", example = "2025-02-17 13:57:35")
    @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime erpSendTime;

    //以下为辅助查询日期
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

    @ApiModelProperty(value = "订单超时日期", example = "2025-02-17")
    @MultiIndexField(mainIndexField = @IndexField(fieldType = FieldType.DATE, dateFormat = "yyyy-MM-dd"),
            otherIndexFields = {@InnerIndexField(suffix = "keyword", fieldType = FieldType.KEYWORD)})
    private LocalDate orderTimeoutDate;

    @IndexField(exist = false)
    @ApiModelProperty(value = "预警超时（天）")
    private Integer warningDay;

    /**
     * 辅助查询 订单确认月份
     */
    @ApiModelProperty(value = "订单确认月份 yyyy-MM")
    @IndexField(fieldType = FieldType.KEYWORD)
    private String orderConfirmationMonth;
}
