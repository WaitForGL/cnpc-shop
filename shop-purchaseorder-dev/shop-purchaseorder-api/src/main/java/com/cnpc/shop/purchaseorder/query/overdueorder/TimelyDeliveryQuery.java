package com.cnpc.shop.purchaseorder.query.overdueorder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

/**
 * @author liu2Yuan
 * @date 2025/7/25 10:51
 * @description: 到货及时率查询条件
 */
@Data
public class TimelyDeliveryQuery {

    @ApiModelProperty(value = "类型 1月度 2季度 3年度 4日期")
    private String type;

    @ApiModelProperty(value = "年份")
    private Integer year;

    @ApiModelProperty(value = "月份列表(以月为维度时，可以统计指定月的数据)")
    private String months;

    @ApiModelProperty(value = "供应商名称")
    private String supplierName;

    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    @ApiModelProperty(value = "开始年度(只有类型是年度才有效)")
    private Integer startYear;

    @ApiModelProperty(value = "结束年度(只有类型是年度才有效)")
    private Integer endYear;

    @ApiModelProperty(value = "开始日期(只有类型是日期才有效)")
    private LocalDate startDate;

    @ApiModelProperty(value = "结束日期(只有类型是日期才有效)")
    private LocalDate endDate;
}
