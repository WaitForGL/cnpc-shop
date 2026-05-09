package com.cnpc.shop.standardcommodity.vo.datastatistics;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author Created by liu2Yuan
 * @description  业务统计所用角色
 * @date Created in 2025/1/14 8:47
 * @modified by ***
 */
@Getter
@Setter
@ToString
public class StatisticsRoleVO {

    @ApiModelProperty(value = "角色code：DEMAND_REPORTER 电商采购专员、ENTERPRISE_EC_ADMIN 电商采购管理员、OPERATION_CLERK 电商运营专员、OPERATION_MANAGER 电商运营管理员、TEAM_LEADER_UNIT 组长单位、MANAGEMENT_TEAM 管理小组、EQUIPMENT_MANAGEMENT 物装管理部、YUNYING_FUHE 运营复核岗")
    private String roleCode;

    @ApiModelProperty(value = "角色标识：0无电商角色身份 1电商采购专员 2电商采购管理员 3电商运营专员 4电商运营管理员 5 组长单位 6 管理小组 7 物装管理部 8 运营复核岗")
    private String roleFlag;
}
