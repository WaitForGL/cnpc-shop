package com.cnpc.shop.standardcommodity.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  需求填报业务统计query
 * @date Created in 2025/1/13 16:20
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class RequestStatisticsQuery {

    @ApiModelProperty(value = "开始年份")
    private Integer yearStart;

    @ApiModelProperty(value = "开始月份")
    private Integer monthStart;

    @ApiModelProperty(value = "结束年份")
    private Integer yearEnd;

    @ApiModelProperty(value = "结束月份")
    private Integer monthEnd;
}
