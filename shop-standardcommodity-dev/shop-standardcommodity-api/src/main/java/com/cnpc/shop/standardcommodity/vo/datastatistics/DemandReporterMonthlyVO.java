package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  电商采购专员-需求提报月度统计vo
 * @date Created in 2025/1/13 16:18
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class DemandReporterMonthlyVO {

    @ApiModelProperty(value = "年份-月份")
    private String monthStr;

    @ApiModelProperty(value = "年份")
    private Integer year;

    @ApiModelProperty(value = "月份")
    private Integer month;

    @ApiModelProperty(value = "业务计数")
    private Integer count;
}
