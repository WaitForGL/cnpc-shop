package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description 电商运营专员-需求提报审核数据统计vo
 * @date Created in 2025/1/13 16:14
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class RoleOperationClerkStatisticsVO {

    @ApiModelProperty(value = "待审核")
    private Integer pendingCount;

    @ApiModelProperty(value = "特性值待定")
    private Integer toBeDeterminedCount;

    @ApiModelProperty(value = "复核驳回")
    private Integer reviewRejectedCount;

    @ApiModelProperty(value = "二次排重")
    private Integer secondDeduplicationCount;

    @ApiModelProperty(value = "组长单位驳回")
    private Integer teamLeaderRejectedCount;
}
