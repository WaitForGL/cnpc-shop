package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName RoleLeaderUnitStatisticsVO
 * @Description 物装部-需求提报审核数据统计vo
 * @Author liu2Yuan
 * @Date 2025/3/13 13:47
 */
@Setter
@Getter
@ToString
public class EquipmentDeptStatisticsVO {

    @ApiModelProperty(value = "公示结果待执行")
    private Integer announcingCount;

    @ApiModelProperty(value = "公示结果已执行")
    private Integer announcedCount;

    @ApiModelProperty(value = "已驳回")
    private Integer disallowCount;
}
