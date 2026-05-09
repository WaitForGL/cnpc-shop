package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @ClassName RoleLeaderUnitStatisticsVO
 * @Description 组长单位-需求提报审核数据统计vo
 * @Author liu2Yuan
 * @Date 2025/3/13 13:47
 */
@Setter
@Getter
@ToString
public class RoleLeaderUnitStatisticsVO {

    @ApiModelProperty(value = "待审核数量（个）")
    private Integer pendingCount;

    @ApiModelProperty(value = "审核通过数量（个）")
    private Integer passCount;

    @ApiModelProperty(value = "审核驳回数量（个）")
    private Integer disallowCount;

    @ApiModelProperty(value = "待评审批次")
    private Integer pendingReviewCount;

    @ApiModelProperty(value = "待会审批次")
    private Integer pendingJointReviewCount;

    @ApiModelProperty(value = "待提报批次")
    private Integer pendingSubmitCount;
}
