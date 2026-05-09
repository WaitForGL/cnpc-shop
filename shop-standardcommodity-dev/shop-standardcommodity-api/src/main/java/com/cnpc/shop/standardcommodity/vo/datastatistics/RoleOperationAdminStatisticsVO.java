package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  电商运营管理员-需求提报数据统计vo
 * @date Created in 2025/1/13 16:14
 * @modified by ***
 */
@Setter
@Getter
@ToString
public class RoleOperationAdminStatisticsVO {

    @ApiModelProperty(value = "待审核")
    private Integer pendingCount;

    @ApiModelProperty(value = "审核通过")
    private Integer passCount;

    @ApiModelProperty(value = "审核拒绝")
    private Integer rejectedCount;

    @ApiModelProperty(value = "审核驳回")
    private Integer disallowCount;

    @ApiModelProperty(value = "已公示商品")
    private Integer announcementCount;
}
