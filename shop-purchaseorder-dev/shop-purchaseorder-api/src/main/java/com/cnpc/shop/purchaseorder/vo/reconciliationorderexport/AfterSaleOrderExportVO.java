package com.cnpc.shop.purchaseorder.vo.reconciliationorderexport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author liu2Yuan
 * @date 2025/6/17 14:20
 * @description: 售后订单导出
 */
@Data
public class AfterSaleOrderExportVO {
    /**
     * 序号
     */
    @ColumnWidth(7)
    @ExcelProperty(value = "序号", index = 0) // index指定列索引（0开始）
    @ApiModelProperty(value = "序号")
    private Integer number;

    /**
     * 供应商名称
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "供应商名称", index = 1)
    @ApiModelProperty(value="供应商名称")
    private String supplierName;

    /**
     * 地区公司
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "地区公司", index = 2)
    @ApiModelProperty(value="地区公司")
    private String regionCompany;

    /**
     * 地区公司名称
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "地区公司名称", index = 3)
    @ApiModelProperty(value="地区公司名称")
    private String regionCompanyName;

    /**
     * 内部组织
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "内部组织", index = 4)
    @ApiModelProperty(value="内部组织")
    private String internalOrganization;

    /**
     * 内部组织名称
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "内部组织名称", index = 5)
    @ApiModelProperty(value="内部组织名称")
    private String internalOrganizationName;

    /**
     * 订单确认日期
     */
    @ColumnWidth(17)
    @ExcelProperty(value = "订单确认日期", index = 6)
    @ApiModelProperty(value="订单确认日期")
    private String orderConfirmationDate;

    /**
     * 采购订单编号
     */
    @ColumnWidth(17)
    @ExcelProperty(value = "采购订单编号", index = 7)
    @ApiModelProperty(value="采购订单编号")
    private String purchaseOrderNo;

    /**
     * 行项目号
     */
    @ColumnWidth(13)
    @ExcelProperty(value = "行项目号", index = 8)
    @ApiModelProperty(value="行项目号")
    private String lineItemNo;

    /**
     * 物料编码
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "物料编码", index = 9)
    @ApiModelProperty(value="物料编码")
    private String materialCode;

    /**
     * 物料描述
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "物料描述", index = 10)
    @ApiModelProperty(value="物料描述")
    private String materialDescription;

    /**
     * 数量
     */
    @ColumnWidth(10)
    @ExcelProperty(value = "原数量", index = 11)
    @ApiModelProperty(value="数量")
    private BigDecimal quantity;

    /**
     * 含税单价
     */
    @ColumnWidth(13)
    @ExcelProperty(value = "含税单价", index = 12)
    @ApiModelProperty(value="含税单价")
    private BigDecimal taxIncludedUnitPrice;

    /**
     * 交易额
     */
    @ColumnWidth(10)
    @ExcelProperty(value = "交易额", index = 13)
    @ApiModelProperty(value="交易额")
    private BigDecimal lineItemTotalPrice;

    /**
     * 售后数量
     */
    @ColumnWidth(10)
    @ExcelProperty(value = "售后", index = 14)
    @ApiModelProperty(value="售后数量")
    private BigDecimal afterSaleQuantity;

    /**
     * 备注
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "备注", index = 15)
    @ApiModelProperty(value="备注")
    private String remark;

//    匹配的云梦泽售后字段
    /**
     * 发起时间
     */
    @ColumnWidth(17)
    @ExcelProperty(value = "发起时间", index = 16)
    @ApiModelProperty(value="发起时间")
    private LocalDateTime initiationTime;

    /**
     * 导入时间
     */
    @ColumnWidth(17)
    @ExcelProperty(value = "导入时间", index = 17)
    @ApiModelProperty(value="导入时间")
    private LocalDateTime importTime;

    /**
     * 商品编码
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "商品编码", index = 18)
    @ApiModelProperty(value="商品编码")
    private String productCode;

    /**
     * 商品名称
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "商品名称", index = 19)
    @ApiModelProperty(value="商品名称")
    private String productName;

    /**
     * 退回数量
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "退回数量", index = 20)
    @ApiModelProperty(value="退回数量")
    private BigDecimal returnQuantity;

    /**
     * 退回原因
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "退回原因", index = 21)
    @ApiModelProperty(value="退回原因")
    private String returnReason;

    /**
     * 退回发起人
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "退回发起人", index = 22)
    @ApiModelProperty(value="退回发起人")
    private String returnInitiator;

    /**
     * 联系方式
     */
    @ColumnWidth(15)
    @ExcelProperty(value = "联系方式", index = 23)
    @ApiModelProperty(value="联系方式")
    private String contactInfo;
}
