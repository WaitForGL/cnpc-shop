package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName RoleLeaderUnitStatisticsVO
 * @Description 管理小组-需求提报审核数据统计vo
 * @Author liu2Yuan
 * @Date 2025/3/13 13:47
 */
@Setter
@Getter
@ToString
public class ManagementTeamStatisticsVO {

    @ApiModelProperty(value = "待评审批次")
    private Integer pendingCount;

    @ApiModelProperty(value = "已评审批次")
    private Integer reviewedCount;

}
