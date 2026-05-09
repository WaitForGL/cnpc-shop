package com.cnpc.shop.purchaseorder.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.dromara.easyes.annotation.IndexField;
import org.dromara.easyes.annotation.rely.Analyzer;
import org.dromara.easyes.annotation.rely.FieldType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author liu2Yuan
 * @date 2025/6/17 10:58
 * @description: 超时订单统计查询条件
 */
@Getter
@Setter
@ToString
public class OverdueOrderQuery {

    @ApiModelProperty(value = "采购订单编号")
    private String purchaseOrderNo;

    @ApiModelProperty(value = "地区公司")
    private String regionCompany;

    @ApiModelProperty(value = "地区公司名称")
    private String regionCompanyName;

    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "采购订单状态")
    private String purchaseOrderStatus;

    @ApiModelProperty(value = "订单确认日期开始范围")
    private LocalDate orderConfirmationDateStart;

    @ApiModelProperty(value = "订单确认日期结束范围")
    private LocalDate orderConfirmationDateEnd;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="是否下一页: 当前页 0 下一页 1")
    private String nxtPage;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="下一页索引")
    private List<Object> nextSearchAfter;

    /**
     * 是否下一页: 当前页 0 下一页 1
     */
    @ApiModelProperty(value="当前页数量")
    private int size;
}
